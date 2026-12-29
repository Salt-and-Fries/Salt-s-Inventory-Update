param(
    [string] $RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
)

$ErrorActionPreference = 'Stop'

$failures = [System.Collections.Generic.List[string]]::new()

function Add-Failure {
    param([string] $Message)
    $failures.Add($Message)
    Write-Host "FAIL $Message" -ForegroundColor Red
}

function Get-MixinClassName {
    param([string] $Root, [string] $Source)
    $relative = [IO.Path]::GetRelativePath($Root, $Source)
    return ($relative -replace '\.java$', '').Replace([IO.Path]::DirectorySeparatorChar, [char]'.')
}

function Assert-File {
    param(
        [string] $Path,
        [string] $Label
    )

    if (-not (Test-Path -LiteralPath $Path -PathType Leaf)) {
        Add-Failure "$Label missing: $Path"
        return $false
    }

    return $true
}

function Assert-Contains {
    param(
        [string] $Path,
        [string] $Text,
        [string] $Label
    )

    if (-not (Assert-File -Path $Path -Label $Label)) {
        return
    }

    $content = Get-Content -LiteralPath $Path -Raw
    if (-not $content.Contains($Text)) {
        Add-Failure "$Label missing text '$Text' in $Path"
    } else {
        Write-Host "PASS $Label" -ForegroundColor Green
    }
}

function Assert-NotContains {
    param(
        [string] $Path,
        [string] $Text,
        [string] $Label
    )

    if (-not (Assert-File -Path $Path -Label $Label)) {
        return
    }

    $content = Get-Content -LiteralPath $Path -Raw
    if ($content.Contains($Text)) {
        Add-Failure "$Label unexpectedly found text '$Text' in $Path"
    } else {
        Write-Host "PASS $Label" -ForegroundColor Green
    }
}

function Assert-Count {
    param(
        [string] $Path,
        [string] $Text,
        [int] $Expected,
        [string] $Label
    )

    if (-not (Assert-File -Path $Path -Label $Label)) {
        return
    }

    $content = Get-Content -LiteralPath $Path -Raw
    $count = ([regex]::Matches($content, [regex]::Escape($Text))).Count
    if ($count -ne $Expected) {
        Add-Failure "$Label expected $Expected occurrence(s) of '$Text' but found $count in $Path"
    } else {
        Write-Host "PASS $Label" -ForegroundColor Green
    }
}

function Assert-Matches {
    param(
        [string] $Path,
        [string] $Pattern,
        [string] $Label
    )

    if (-not (Assert-File -Path $Path -Label $Label)) {
        return
    }

    $content = Get-Content -LiteralPath $Path -Raw
    if (-not [regex]::IsMatch($content, $Pattern)) {
        Add-Failure "$Label missing pattern '$Pattern' in $Path"
    } else {
        Write-Host "PASS $Label" -ForegroundColor Green
    }
}

function Assert-NotMatches {
    param(
        [string] $Path,
        [string] $Pattern,
        [string] $Label
    )

    if (-not (Assert-File -Path $Path -Label $Label)) {
        return
    }

    $content = Get-Content -LiteralPath $Path -Raw
    if ([regex]::IsMatch($content, $Pattern)) {
        Add-Failure "$Label unexpectedly matched pattern '$Pattern' in $Path"
    } else {
        Write-Host "PASS $Label" -ForegroundColor Green
    }
}

function Assert-JavaMethodMatches {
    param(
        [string] $Path,
        [string] $SignaturePattern,
        [string] $Pattern,
        [string] $Label
    )

    if (-not (Assert-File -Path $Path -Label $Label)) {
        return
    }

    # Bound checks to the complete method, ignoring braces and guard text in comments/literals.
    # A source refactor may grow a method without weakening the condition we need to protect.
    $content = Get-Content -LiteralPath $Path -Raw
    $ignoredTokens = '(?s)//[^\r\n]*|/\*.*?\*/|"(?:\\.|[^"\\])*"|''(?:\\.|[^''\\])*'''
    $code = [regex]::Replace($content, $ignoredTokens, ' ')
    $signature = [regex]::Match($code, $SignaturePattern + '\s*\{')
    if (-not $signature.Success) {
        Add-Failure "$Label missing method '$SignaturePattern' in $Path"
        return
    }

    $bodyStart = $signature.Index + $signature.Length
    $depth = 1
    foreach ($brace in [regex]::Matches($code.Substring($bodyStart), '[{}]')) {
        if ($brace.Value -eq '{') {
            $depth++
        } else {
            $depth--
        }
        if ($depth -eq 0) {
            $body = $code.Substring($bodyStart, $brace.Index)
            if (-not [regex]::IsMatch($body, $Pattern)) {
                Add-Failure "$Label missing method-body pattern '$Pattern' in $Path"
            } else {
                Write-Host "PASS $Label" -ForegroundColor Green
            }
            return
        }
    }

    Add-Failure "$Label has an unclosed method body in $Path"
}

function Get-Sha256 {
    param([string] $Path)

    $stream = [System.IO.File]::OpenRead($Path)
    $sha256 = [System.Security.Cryptography.SHA256]::Create()
    try {
        return [System.BitConverter]::ToString($sha256.ComputeHash($stream))
    } finally {
        $sha256.Dispose()
        $stream.Dispose()
    }
}

$versions = @(
    '1.20.1',
    '1.21.1',
    '1.21.11',
    '26.1.2',
    '26.2',
    '26.3'
)

$loaderMatrix = @(
    @{ Version = '1.20.1'; Loader = 'fabric'; LoaderClass = 'SaltsInventoryUpdateFabric.java'; ClientClass = 'SaltsInventoryUpdateFabricClient.java'; Metadata = 'fabric.mod.json'; MetadataKind = 'fabric' },
    @{ Version = '1.20.1'; Loader = 'forge'; LoaderClass = 'SaltsInventoryUpdateForge.java'; Metadata = 'META-INF/mods.toml'; MetadataKind = 'toml' },
    @{ Version = '1.21.1'; Loader = 'fabric'; LoaderClass = 'SaltsInventoryUpdateFabric.java'; ClientClass = 'SaltsInventoryUpdateFabricClient.java'; Metadata = 'fabric.mod.json'; MetadataKind = 'fabric' },
    @{ Version = '1.21.1'; Loader = 'neoforge'; LoaderClass = 'SaltsInventoryUpdateNeoForge.java'; Metadata = 'META-INF/neoforge.mods.toml'; MetadataKind = 'toml' },
    @{ Version = '1.21.11'; Loader = 'fabric'; LoaderClass = 'SaltsInventoryUpdateFabric.java'; ClientClass = 'SaltsInventoryUpdateFabricClient.java'; Metadata = 'fabric.mod.json'; MetadataKind = 'fabric' },
    @{ Version = '1.21.11'; Loader = 'neoforge'; LoaderClass = 'SaltsInventoryUpdateNeoForge.java'; Metadata = 'META-INF/neoforge.mods.toml'; MetadataKind = 'toml' },
    @{ Version = '26.1.2'; Loader = 'fabric'; LoaderClass = 'SaltsInventoryUpdateFabric.java'; ClientClass = 'SaltsInventoryUpdateFabricClient.java'; Metadata = 'fabric.mod.json'; MetadataKind = 'fabric' },
    @{ Version = '26.1.2'; Loader = 'neoforge'; LoaderClass = 'SaltsInventoryUpdateNeoForge.java'; Metadata = 'META-INF/neoforge.mods.toml'; MetadataKind = 'toml' },
    @{ Version = '26.2'; Loader = 'fabric'; LoaderClass = 'SaltsInventoryUpdateFabric.java'; ClientClass = 'SaltsInventoryUpdateFabricClient.java'; Metadata = 'fabric.mod.json'; MetadataKind = 'fabric' },
    @{ Version = '26.2'; Loader = 'neoforge'; LoaderClass = 'SaltsInventoryUpdateNeoForge.java'; Metadata = 'META-INF/neoforge.mods.toml'; MetadataKind = 'toml' },
    @{ Version = '26.3'; Loader = 'fabric'; LoaderClass = 'SaltsInventoryUpdateFabric.java'; ClientClass = 'SaltsInventoryUpdateFabricClient.java'; Metadata = 'fabric.mod.json'; MetadataKind = 'fabric' },
    @{ Version = '26.3'; Loader = 'neoforge'; LoaderClass = 'SaltsInventoryUpdateNeoForge.java'; Metadata = 'META-INF/neoforge.mods.toml'; MetadataKind = 'toml' }
)

$baseMenus = @(
    'GENERIC_9x1',
    'GENERIC_9x2',
    'GENERIC_9x3',
    'GENERIC_9x4',
    'GENERIC_9x5',
    'GENERIC_9x6',
    'GENERIC_3x3',
    'ANVIL',
    'BEACON',
    'BLAST_FURNACE',
    'BREWING_STAND',
    'CRAFTING',
    'ENCHANTMENT',
    'FURNACE',
    'GRINDSTONE',
    'HOPPER',
    'LOOM',
    'MERCHANT',
    'SHULKER_BOX',
    'SMITHING',
    'SMOKER',
    'CARTOGRAPHY_TABLE',
    'STONECUTTER'
)

$payloads = @(
    'InventorySlotPurchasePayload',
    'InventoryExpansionSyncPayload',
    'DesktopHelloPayload',
    'DesktopHelloAckPayload',
    'DesktopModePayload',
    'DesktopClickPayload',
    'DesktopQuickMovePayload',
    'DesktopButtonPayload',
    'DesktopPlaceRecipePayload',
    'DesktopJeiTransferPayload',
    'DesktopRenamePayload',
    'DesktopCustomPayload',
    'DesktopCloseSessionPayload',
    'DesktopSessionVisibilityPayload',
    'DesktopOpenLinkedSourcesPayload',
    'DesktopOpenSessionPayload',
    'DesktopSlotPayload',
    'DesktopDataPayload',
    'DesktopCarriedPayload',
    'DesktopGhostRecipePayload',
    'DesktopSessionClosedPayload',
    'DesktopMerchantOffersPayload'
)

foreach ($version in $versions) {
    Write-Host "== $version shared source ==" -ForegroundColor Cyan

    $fabricRoot = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update"
    $client = Join-Path $fabricRoot 'client\InventoryDesktopScreen.java'
    $clientSession = Join-Path $fabricRoot 'client\DesktopContainerSession.java'
    Assert-JavaMethodMatches -Path $client -SignaturePattern 'public void removeSession\(int sessionId\)' -Pattern '(?s)DesktopContainerSession session = this\.session\(sessionId\);.*this\.sessions\.remove\(session\);\s*try\s*\{.*this\.removeSessionWindows\(session\);\s*\}\s*finally\s*\{\s*session\.close\(\);\s*\}' -Label "$version server closure releases the detached session even without a window"
    Assert-JavaMethodMatches -Path $clientSession -SignaturePattern '(?m)^    public void close\(\)' -Pattern '(?s)this\.closed = true;.*this\.sourceLock\.close\(\);' -Label "$version closing a client session releases its item-source lease"
    Assert-Contains -Path $client -Text 'return this.window.kind == WindowKind.CHARACTER ? characterContentX(this.window)' -Label "$version Character attachments use the player-preview origin"
    Assert-Contains -Path $client -Text 'return this.window.kind == WindowKind.CHARACTER ? characterContentY(this.window)' -Label "$version Character attachment input and drawing share the same origin"
    Assert-Contains -Path $client -Text 'this.clampWindowIntoDesktop(this.movingWindow, 0);' -Label "$version drag keeps the full visual window inside all four edges"
    Assert-NotContains -Path $client -Text 'this.desktopHeight() - TOP_BAR_HEIGHT));' -Label "$version no title-only bottom boundary"
    Assert-JavaMethodMatches -Path $client -SignaturePattern 'protected void init\(\)' -Pattern '(?s)clampInitialWindowSize\(window\);.*?apiResized\(window\);.*?clampWindowIntoDesktop\(window, 0\);.*?apiMoved\(window\);' -Label "$version viewport changes recover full window bounds"
    $server = Join-Path $fabricRoot 'server\DesktopContainerSessions.java'
    $packets = Join-Path $fabricRoot 'network\DesktopPackets.java'
    $windowedClient = Join-Path $fabricRoot 'client\WindowedInventoryClient.java'
    $config = Join-Path $fabricRoot 'client\SaltsInventoryConfig.java'
    $configScreen = Join-Path $fabricRoot 'client\SaltsInventoryConfigScreen.java'
    $containerClient = Join-Path $fabricRoot 'client\DesktopContainerClient.java'
    $stateStore = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\client\DesktopWindowStateStore.java'
    $inventoryMixin = Join-Path $fabricRoot 'mixin\InventoryExpansionInventoryMixin.java'
    $inventorySlot = Join-Path $fabricRoot 'inventory\InventoryExpansionSlot.java'
    $craftingMenuMixin = Join-Path $fabricRoot 'mixin\server\CraftingMenuMixin.java'
    $serverPlayerMixin = Join-Path $fabricRoot 'mixin\server\ServerPlayerInventoryExpansionMixin.java'
    $deathMixin = if ($version -eq '1.21.1') {
        Join-Path $fabricRoot 'mixin\server\ServerPlayerMixin.java'
    } else {
        $serverPlayerMixin
    }
$tomsPayloads = Join-Path $RepoRoot "compatibility\versions\$version\fabric\src\main\java\com\salts_inventory_update\compat\toms_storage\TomsStoragePayloads.java"
    $language = Join-Path $RepoRoot "versions\$version\common\src\main\resources\assets\salts_inventory_update\lang\en_us.json"
    $mixinConfig = Join-Path $RepoRoot "versions\$version\common\src\main\resources\salts_inventory_update.mixins.json"

    $menus = [System.Collections.Generic.List[string]]::new()
    $baseMenus | ForEach-Object { $menus.Add($_) }
    if ($version -ne '1.20.1') {
        $menus.Add('CRAFTER_3x3')
    }

    foreach ($menu in $menus) {
        Assert-Contains -Path $client -Text "MenuType.$menu" -Label "$version client menu $menu"
        Assert-Contains -Path $server -Text "MenuType.$menu" -Label "$version server menu $menu"
    }

    foreach ($payload in $payloads) {
        Assert-Contains -Path $packets -Text $payload -Label "$version packet $payload"
    }

    Assert-Contains -Path $packets -Text 'desktop_ready' -Label "$version legacy protocol detector"
    Assert-Matches -Path $packets -Pattern 'Desktop(?:SourceLink|LinkSessions|Link)Payload' -Label "$version authenticated link mutation payload"
    Assert-Matches -Path $packets -Pattern '(?:DesktopAuthenticatedPayload|MutationStamp|sessionToken)' -Label "$version session mutation authorization"
    Assert-NotContains -Path $packets -Text 'List<Integer> recipeSlotIds' -Label "$version recipe transfer does not trust client slot IDs"
    Assert-NotContains -Path $packets -Text 'DesktopJeiTransferRequirement' -Label "$version recipe transfer does not trust client ingredients"

    Assert-NotContains -Path $packets -Text 'PIN_MODE_GHOST_PINNED' -Label "$version removes ghost pin packets"
    Assert-Contains -Path $packets -Text 'QUICK_TARGET_HOTBAR' -Label "$version quick move target"
    $characterKey = if ($version -eq '26.3') { 'InputConstants.KEY_C' } else { 'GLFW_KEY_C' }
    $mouseFocusDefault = if ($version -eq '26.3') { 'InputConstants.KEY_LALT' } else { 'GLFW_KEY_LEFT_ALT' }
    Assert-Contains -Path $windowedClient -Text $characterKey -Label "$version character keybind"
    Assert-Contains -Path $windowedClient -Text '"key.salts_inventory_update.mouse_focus"' -Label "$version mouse focus keybind registration"
    Assert-Contains -Path $windowedClient -Text $mouseFocusDefault -Label "$version mouse focus default key"
    Assert-Contains -Path $windowedClient -Text 'getBoundKeyOf(mouseFocusKey)' -Label "$version configurable mouse focus polling"
    Assert-Contains -Path $windowedClient -Text 'isKeyModifierActive(mouseFocusKey)' -Label "$version mouse focus modifier polling"
    $leftAlt = if ($version -eq '26.3') { 'InputConstants\.KEY_LALT' } else { 'GLFW\.GLFW_KEY_LEFT_ALT' }
    $rightAlt = if ($version -eq '26.3') { 'InputConstants\.KEY_RALT' } else { 'GLFW\.GLFW_KEY_RIGHT_ALT' }
    Assert-JavaMethodMatches -Path $windowedClient -SignaturePattern 'public static boolean isMouseFocusKeyDown\(Minecraft minecraft\)' -Pattern "if \(mouseFocusKey\.isDefault\(\)\) \{\s*return focusKeyDown\(minecraft, $leftAlt\) \|\| focusKeyDown\(minecraft, $rightAlt\);" -Label "$version default right Alt compatibility"
    Assert-Contains -Path $windowedClient -Text 'screen == null && isMouseFocusKeyDown(minecraft)' -Label "$version hotbar-only custom focus key"
    Assert-Contains -Path $windowedClient -Text 'isHotbarOnly() && !mouseFocusDown' -Label "$version hotbar-only custom focus release"
    $instructions = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\client\InstructionsPage.java'
    Assert-Contains -Path $client -Text 'this.guide.pages(this.isRecipeBrowserInstalled(), DesktopClientApi.helpPages())' -Label "$version renders shared instructions with registered help"
    Assert-Count -Path $instructions -Text 'InstructionsLine.mouseFocus(' -Expected 2 -Label "$version dynamic mouse focus help variants"
    Assert-Contains -Path $instructions -Text 'WindowedInventoryClient.mouseFocusKeyName()' -Label "$version live mouse focus help label"
    Assert-Contains -Path $language -Text '"key.salts_inventory_update.mouse_focus"' -Label "$version mouse focus translation"
    Assert-Contains -Path $windowedClient -Text '"saltsinventory"' -Label "$version client command root"
    Assert-Contains -Path $windowedClient -Text '"config"' -Label "$version config command"
    Assert-Contains -Path $windowedClient -Text 'FunctionalTestHarness' -Label "$version functional hook"
    Assert-Contains -Path $config -Text 'enableMod' -Label "$version config enableMod"
    Assert-Contains -Path $config -Text 'expandableInventory' -Label "$version config expandableInventory"
    Assert-NotMatches -Path $config -Pattern 'enableGhostPins|minimizableWindows|ghostWindowOpacity' -Label "$version removes retired window settings"
    Assert-NotMatches -Path $client -Pattern 'WindowControl\.MINIMIZE|window\.minimized|window\.ghosted' -Label "$version removes collapsed and ghost window behavior"
    Assert-Contains -Path $server -Text 'opener.salts_inventory_update$setOpenerVisible(player, visible)' -Label "$version persistent visibility owns native container viewers"
    Assert-Contains -Path $config -Text 'globalPins' -Label "$version config global pins"
    Assert-Contains -Path $configScreen -Text '"global_pins"' -Label "$version global pins config screen"
    Assert-Contains -Path $language -Text '"config.salts_inventory_update.global_pins"' -Label "$version global pins translation"
    Assert-Contains -Path $stateStore -Text 'globalWindows' -Label "$version global window state partition"
    Assert-Contains -Path $stateStore -Text 'source:block:' -Label "$version block window pins remain world scoped"
    Assert-Contains -Path $stateStore -Text 'source:chest:' -Label "$version chest window pins remain world scoped"

    Assert-Contains -Path $server -Text 'BoundedLinkGraph' -Label "$version server-owned bounded link graph"
    Assert-Contains -Path $server -Text 'RecipeTransfer.simulate(' -Label "$version delegates transfer to the shared simulation"
    $transfer = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\server\RecipeTransfer.java'
    Assert-Contains -Path $transfer -Text 'BoundedTransferPlanner' -Label "$version bounded shared recipe-transfer planner"
    Assert-Contains -Path $server -Text 'SecureRandom' -Label "$version cryptographic session nonces"
    Assert-Contains -Path $server -Text 'TokenBucket' -Label "$version bounded request rates"
    Assert-Contains -Path $server -Text 'MAX_DESKTOP_SESSIONS' -Label "$version server session aggregate cap"
    Assert-Contains -Path $server -Text 'WeakReference' -Label "$version exact block-entity source identity"
    Assert-Matches -Path $server -Pattern 'PROTOCOL_REJECT' -Label "$version once-only protocol rejection state"
    Assert-Contains -Path $server -Text 'capabilityForSession' -Label "$version session-derived base capability gate"
    Assert-Matches -Path $server -Pattern '(?:serverHandlerCallbackDepth|handlerCallbackDepth|callbackDepth)' -Label "$version nested handler callback tracking"
    Assert-Matches -Path $server -Pattern '(?:serverHandlerBroadcastPending|handlerBroadcastPending|pendingCallbackBroadcast)' -Label "$version coalesced handler broadcasts"
    Assert-Contains -Path $server -Text 'quarantineServerHandler' -Label "$version faulting server handler quarantine"
    Assert-Contains -Path $server -Text 'Double.isFinite(range)' -Label "$version finite interaction-range validation"
    Assert-Contains -Path $server -Text 'SLOT_CLICKED_OUTSIDE' -Label "$version strict negative click-slot validation"
    Assert-Contains -Path $server -Text 'payload.targetKind() < DesktopPackets.QUICK_TARGET_DEFAULT' -Label "$version quick-move target discriminator lower bound"
    Assert-Matches -Path $packets -Pattern 'public static final int QUICK_TARGET_PLAYER_EQUIPMENT\s*=\s*3\s*;' -Label "$version quick-move equipment destination discriminator"
    Assert-Matches -Path $packets -Pattern 'public static final int QUICK_TARGET_PLAYER_STORAGE\s*=\s*4\s*;' -Label "$version quick-move storage destination discriminator"
    Assert-JavaMethodMatches -Path $server -SignaturePattern 'private static void quickMove\(ServerPlayer player, DesktopQuickMovePayload payload\)' -Pattern 'if\s*\(\s*payload\.targetKind\(\)\s*<\s*DesktopPackets\.QUICK_TARGET_DEFAULT\s*\|\|\s*payload\.targetKind\(\)\s*>\s*DesktopPackets\.QUICK_TARGET_PLAYER_STORAGE\b' -Label "$version quick-move target discriminator upper bound"
    if ($version -eq '1.20.1') {
        Assert-JavaMethodMatches -Path $server -SignaturePattern 'static boolean usesNativeQuickMove\(int targetKind, AbstractContainerMenu menu, int slotIndex\)' -Pattern '^\s*if \(targetKind == DesktopPackets\.QUICK_TARGET_DEFAULT && DesktopMenuBindings\.useNativeQuickMove\(menu\)\)\s*return true;\s*return \(targetKind == DesktopPackets\.QUICK_TARGET_DEFAULT \|\| targetKind == DesktopPackets\.QUICK_TARGET_PLAYER_STORAGE\)\s*&& isVanillaResultSlot\(menu, slotIndex\);' -Label "$version explicit session target bypasses vanilla result routing"
        Assert-JavaMethodMatches -Path $server -SignaturePattern 'static boolean permitsVirtualAction\([^)]*\)' -Pattern '^\s*return targetKind == DesktopPackets\.QUICK_TARGET_DEFAULT\s*&& DesktopMenuBindings\.isVirtualSlot\(menu, slot\) && DesktopMenuBindings\.useNativeQuickMove\(menu\);' -Label "$version virtual slots require native default routing"
        Assert-JavaMethodMatches -Path $server -SignaturePattern 'private static void quickMove\(ServerPlayer player, DesktopQuickMovePayload payload\)' -Pattern 'boolean nativeMove = mayPickup\s*\? usesNativeQuickMove\(payload\.targetKind\(\), source\.menu, payload\.sourceSlotIndex\(\)\)\s*: permitsVirtualAction\(payload\.targetKind\(\), source\.menu, source\.slot\);\s*if \(!mayPickup && !nativeMove\) return;\s*if \(nativeMove\) \{' -Label "$version quick-move applies the native result destination gate"
    } else {
        $craftingResultExclusion = switch ($version) {
            '1.21.1' { '\s*&&\s*!\(source\.menu instanceof CraftingMenu\s*\|\|\s*source\.menu instanceof InventoryMenu\)' }
            default { '\s*&&\s*!\(source\.menu instanceof AbstractCraftingMenu\)' }
        }
        Assert-JavaMethodMatches -Path $server -SignaturePattern 'private static boolean usesNativeResultQuickMove\(int targetKind, SlotSource source, int slotIndex\)' -Pattern "return\s+\(targetKind\s*==\s*DesktopPackets\.QUICK_TARGET_DEFAULT\s*\|\|\s*targetKind\s*==\s*DesktopPackets\.QUICK_TARGET_PLAYER_STORAGE$craftingResultExclusion\)\s*&&\s*isVanillaResultSource\(source,\s*slotIndex\)\s*;" -Label "$version explicit session target bypasses vanilla result routing"
        Assert-JavaMethodMatches -Path $server -SignaturePattern 'private static void quickMove\(ServerPlayer player, DesktopQuickMovePayload payload\)' -Pattern 'if\s*\(usesNativeResultQuickMove\(payload\.targetKind\(\),\s*source,\s*payload\.sourceSlotIndex\(\)\)\)\s*\{' -Label "$version quick-move applies the native result destination gate"
    }
    Assert-Contains -Path $server -Text 'public static void syncCraftingResult' -Label "$version detached crafting result custom sync"
    Assert-Contains -Path $craftingMenuMixin -Text 'DesktopContainerSessions.syncCraftingResult' -Label "$version crafting result recalculation bridge"
    Assert-Contains -Path $mixinConfig -Text 'server.CraftingMenuMixin' -Label "$version crafting result mixin registration"
    Assert-Matches -Path $server -Pattern '(?s)clickMenu\(payload\.debugId\(\), player, sessions, session\.menu,.{0,500}sessions\.broadcastAll\(player\)' -Label "$version container clicks finalize all shared menus"
    if ($version -ne '1.20.1') {
        Assert-Contains -Path $craftingMenuMixin -Text 'method = "finishPlacingRecipe"' -Label "$version recipe placement result bridge"
    }
    Assert-Matches -Path $server -Pattern '(?s)sendCarriedChange\([^)]*ItemStack stack\).{0,1400}(?:this\.)?player\.inventoryMenu\.getCarried\(\)' -Label "$version detached synchronizer preserves canonical player cursor"
    Assert-Contains -Path $server -Text 'mayInteract(player, pos)' -Label "$version linked-source protection check"
    Assert-NotContains -Path $server -Text 'SaltsInventoryRuntime' -Label "$version server decisions do not use client-global config"
    Assert-NotContains -Path $server -Text 'DesktopJeiTransferRequirement' -Label "$version server ignores client ingredient authority"
    Assert-NotContains -Path $server -Text 'ThreadLocalRandom' -Label "$version server authorization tokens are not predictable PRNG output"
    Assert-NotContains -Path $containerClient -Text 'ThreadLocalRandom' -Label "$version client handshake nonce uses secure randomness"
    Assert-Matches -Path $containerClient -Pattern 'MODE_(?:RESEND|REFRESH)_INTERVAL_TICKS' -Label "$version dropped mode updates eventually converge"
    if ($version -eq '1.20.1') {
        Assert-Matches -Path $server -Pattern '(?s)syncCarried\([^)]*\).{0,600}syncPlayerMenuState\(player\)' -Label "$version carried sync acknowledges player menu state"
    }
    if ($version -eq '1.21.1') {
        Assert-Matches -Path $containerClient -Pattern '(?s)DesktopCarriedPayload\.TYPE.{0,800}CONNECTION\.authorizes\(payload\.connectionNonce\(\), 0L, false\).{0,300}payload\.playerSessionToken\(\) != playerSessionToken.{0,500}applyCarriedUpdate\(context\.client\(\), payload\.stateId\(\), payload\.carried\(\)\)' -Label "$version carried payload authenticates its player session before applying authoritative cursor state"
        Assert-Matches -Path $containerClient -Pattern '(?s)static void applyCarriedUpdate\(.{0,900}menu\.setItem\(slotIndex, stateId,.{0,400}screen\.setSharedCarried\(carried\)' -Label "$version acknowledges cursor-only revisions before the next desktop interaction"
    }
    Assert-Contains -Path $containerClient -Text 'MAX_DESKTOP_SESSIONS' -Label "$version client session aggregate cap"
    Assert-Contains -Path $stateStore -Text 'AtomicUtf8File' -Label "$version atomic state persistence"
    Assert-Contains -Path $stateStore -Text 'StableStateIdentity' -Label "$version stable private world identity"
    Assert-Matches -Path $stateStore -Pattern '(?:hasSafeSnbtStructure|isSafeLocalState)' -Label "$version bounded local SNBT parser input"
    Assert-Contains -Path $tomsPayloads -Text 'MAX_TOMS_COMPRESSED_BYTES' -Label "$version Tom's compressed payload cap"
    Assert-Contains -Path $tomsPayloads -Text 'MAX_TOMS_DECOMPRESSED_BYTES' -Label "$version Tom's decompressed payload cap"
    Assert-Contains -Path $tomsPayloads -Text 'MAX_TOMS_DEPTH' -Label "$version Tom's NBT depth cap"
    Assert-Contains -Path $tomsPayloads -Text 'MAX_TOMS_NODES' -Label "$version Tom's NBT node cap"
    Assert-Contains -Path $tomsPayloads -Text 'MAX_TOMS_STRING_BYTES' -Label "$version Tom's NBT string cap"
    Assert-Contains -Path $tomsPayloads -Text 'MAX_TOMS_PRIMITIVE_ARRAY_BYTES' -Label "$version Tom's NBT primitive-array cap"
    Assert-Contains -Path $tomsPayloads -Text 'StackOverflowError' -Label "$version Tom's recursive decoder fail-safe"
    Assert-Contains -Path $config -Text 'MAX_FORCED_MENU_IDS' -Label "$version forced-menu config count cap"
    Assert-Contains -Path $config -Text 'MAX_IDENTIFIER_LENGTH' -Label "$version forced-menu identifier length cap"
    Assert-Contains -Path $inventorySlot -Text 'isGameplay' -Label "$version dormant extra slots reject vanilla access"
    Assert-Contains -Path $inventorySlot -Text 'boolean isActive()' -Label "$version extra-slot activation gate"
    Assert-Contains -Path $inventorySlot -Text 'boolean mayPickup(Player player)' -Label "$version extra-slot pickup gate"
    Assert-Contains -Path $inventorySlot -Text 'boolean mayPlace(ItemStack stack)' -Label "$version extra-slot placement gate"
    Assert-Matches -Path $inventoryMixin -Pattern '(?s)isExpansionInventoryEmpty\([^)]*\).{0,220}if \(\s*cir\.getReturnValueZ\(\)\s*&&\s*!InventoryExpansion\.access' -Label "$version extra contents remain visible to lifecycle isEmpty"
    Assert-Contains -Path $deathMixin -Text 'method = "die"' -Label "$version transient menu inputs close before death drops"
    Assert-Contains -Path $serverPlayerMixin -Text 'method = "restoreFrom"' -Label "$version player replacement state transfer"
}

foreach ($version in $versions) {
    Write-Host "== $version return hotbar to inventory ==" -ForegroundColor Cyan

    $hotbarFabricRoot = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update"
    $hotbarClient = Join-Path $hotbarFabricRoot 'client\InventoryDesktopScreen.java'
    $hotbarConfig = Join-Path $hotbarFabricRoot 'client\SaltsInventoryConfig.java'
    $hotbarConfigScreen = Join-Path $hotbarFabricRoot 'client\SaltsInventoryConfigScreen.java'
    $hotbarWindowedClient = Join-Path $hotbarFabricRoot 'client\WindowedInventoryClient.java'
    $hotbarMixinClass = if ($version -in @('26.2', '26.3')) { 'HudMixin.java' } else { 'GuiMixin.java' }
    $hotbarHudMixin = Join-Path $hotbarFabricRoot "mixin\client\$hotbarMixinClass"
    $hotbarRenderMethod = switch ($version) {
        '1.20.1' { 'renderHotbar' }
        '1.21.1' { 'renderItemHotbar' }
        '1.21.11' { 'renderItemHotbar' }
        default { 'extractItemHotbar' }
    }
    $hotbarLanguage = Join-Path $RepoRoot "versions\$version\common\src\main\resources\assets\salts_inventory_update\lang\en_us.json"

Assert-Contains -Path $hotbarConfig -Text 'public boolean returnHotbarToInventory = false;' -Label "$version return-hotbar config defaults off"
Assert-Contains -Path $hotbarConfig -Text 'this.returnHotbarToInventory = defaults.returnHotbarToInventory;' -Label "$version return-hotbar config resets to default"
Assert-Contains -Path $hotbarConfigScreen -Text '"return_hotbar_to_inventory"' -Label "$version return-hotbar config-screen toggle"
Assert-Contains -Path $hotbarConfigScreen -Text 'config.returnHotbarToInventory = value' -Label "$version return-hotbar config-screen update"
Assert-Contains -Path $hotbarLanguage -Text '"config.salts_inventory_update.return_hotbar_to_inventory"' -Label "$version return-hotbar translation"
Assert-Matches -Path $hotbarLanguage -Pattern '(?i)"config\.salts_inventory_update\.return_hotbar_to_inventory\.description": "[^"]*creative' -Label "$version return-hotbar description covers Creative"
Assert-Matches -Path $instructions -Pattern '(?i)Enable Return Hotbar to Inventory[^\r\n]*Creative' -Label "$version in-game instructions cover Creative"

Assert-Contains -Path $hotbarHudMixin -Text "@Inject(method = `"$hotbarRenderMethod`", at = @At(`"HEAD`"), cancellable = true)" -Label "$version vanilla hotbar cancellable injection"
Assert-Contains -Path $hotbarHudMixin -Text 'WindowedInventoryClient.shouldHideHotbar()' -Label "$version vanilla hotbar cancellation predicate"
Assert-Contains -Path $hotbarWindowedClient -Text 'public static boolean shouldHideHotbar()' -Label "$version hotbar visibility predicate"
Assert-Matches -Path $hotbarWindowedClient -Pattern '(?s)public static boolean shouldHideHotbar\(\).{0,700}(?:returnHotbarToInventory.{0,400}screen\.hasWindows\(\)|screen\.hasWindows\(\).{0,400}returnHotbarToInventory)' -Label "$version hotbar hidden only for configured open windows"

Assert-Contains -Path $hotbarClient -Text 'private static final int INVENTORY_HOTBAR_GAP' -Label "$version inventory hotbar gap constant"
Assert-Contains -Path $hotbarClient -Text 'private static final int INVENTORY_HOTBAR_WIDTH' -Label "$version inventory hotbar width constant"
Assert-Contains -Path $hotbarClient -Text 'private static final int INVENTORY_HOTBAR_RESERVED_HEIGHT = INVENTORY_HOTBAR_GAP + SLOT_SIZE;' -Label "$version inventory hotbar reserved-height marker"
Assert-Contains -Path $hotbarClient -Text 'usesInventoryWindowHotbar()' -Label "$version inventory hotbar mode helper"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private void renderInventoryWindow\([^)]*\).{0,1600}renderInventoryHotbar\(' -Label "$version inventory window renders embedded hotbar"
Assert-Matches -Path $hotbarClient -Pattern '(?s)this\.kind == WindowKind\.INVENTORY.{0,2200}inventoryHotbarSlotAt\(' -Label "$version inventory window hits embedded hotbar"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private int minResizableWidth\(InventoryWindow window\).{0,1200}INVENTORY_HOTBAR_WIDTH' -Label "$version inventory minimum width reserves hotbar"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private SlotGridLayout storageLayout\([^)]*\)\s*\{\s*return SlotGridLayout\.fit\([^,]+,\s*window\.height - TOP_BAR_HEIGHT - WINDOW_CONTENT_PADDING \* 2 - inventoryHotbarReservedHeight\(window\),' -Label "$version inventory grid layout reserves hotbar row"

Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private static boolean workspaceInventoryHud\(\)' -Pattern 'return\s+singleton\s*!=\s*null\s*&&\s*singleton\.workspaceHud\s*&&\s*singleton\.externallyPresented\(\)\s*\|\|\s*SaltsInventoryConfig\.get\(\)\.returnHotbarToInventory\s*;' -Label "$version workspace inventory HUD retains the return-hotbar config fallback"
Assert-Contains -Path (Join-Path $hotbarFabricRoot 'client\InventoryKeyHoldController.java') -Text 'RecipeBrowserBridge.isNativeTextInputActive()' -Label "$version native recipe search keeps keyboard focus"
Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'public boolean mouseReleased\(MouseButtonEvent event\)' -Pattern 'MOUSE_BUTTON_RIGHT\) this\.stopWorldUse\(\);\s*this\.enforceApiModal\(\);' -Label "$version world use ends before UI release handling"
Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private void stopWorldUse\(\)' -Pattern '(?s)wasUsingWorld && .*?this\.minecraft\.player == this\.owner.*?releaseUsingItem\(this\.owner\)' -Label "$version item release respects the current player and use owner"
Assert-Contains -Path $hotbarClient -Text 'geometry.kind() == DesktopHudSlot.Kind.PLAYER_INVENTORY' -Label "$version detached HUD resolves physical equipment"
if ($version -in @('1.20.1', '1.21.1')) {
    Assert-Contains -Path $hotbarClient -Text 'RecipeBookMenuScope.initialize(this.minecraft, recipeBook, syntheticWidth, syntheticHeight, recipeMenu);' -Label "$version detached recipe book restores the prior menu"
}
if ($version -in @('1.20.1', '1.21.1', '26.3')) {
    Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private boolean playerView\(\)' -Pattern 'return this\.window\.kind == WindowKind\.CHARACTER \|\| this\.window\.kind == WindowKind\.INVENTORY\s*\|\| this\.window\.kind == WindowKind\.CREATIVE;' -Label "$version includes Character, Inventory and Creative in player views"
    Assert-Contains -Path $hotbarClient -Text 'return this.playerView() ? DesktopPackets.PLAYER_MENU_SESSION : this.window.sessionId();' -Label "$version Character attachments use the player menu session"
    $characterAttachments = 'this\.builtinAttachments\(window\)'
    Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private boolean characterShowsOffhand\([^)]*\)' -Pattern "return\s+workspaceInventoryHud\(\)\s*\|\|\s*$characterAttachments\.stream\(\)\.anyMatch\(a -> a\.requestsBuiltinSlot\(45\)\);" -Label "$version character offhand allows the active public attachment request alongside the config"
    Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private List<DesktopBuiltinAttachment> builtinAttachments\([^)]*\)' -Pattern 'for \(var attachment : window\.builtinAttachments\) \{\s*if \(attachment\.isolatesContent\(\)\) return List\.of\(attachment\);\s*\}\s*return window\.builtinAttachments;' -Label "$version exclusive character page isolates its builtin attachments"
    $characterOffhandGate = 'this\.characterShowsOffhand\(window\)'
} else {
    $characterOffhandGate = 'workspaceInventoryHud\(\)'
}
Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private void renderCharacterWindow\([^)]*\)' -Pattern "if\s*\($characterOffhandGate\)\s*\{\s*Slot offhand\s*=\s*offhandSlot\(menu\);\s*if\s*\(offhand\s*!=\s*null\)" -Label "$version character window conditionally renders offhand"
Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private @Nullable SlotHit characterOffhandSlotAt\([^)]*\)' -Pattern "(?s)\A\s*if\s*\(!$characterOffhandGate\)\s*\{\s*return null;\s*\}.*?Slot slot\s*=\s*offhandSlot\(playerMenu\);" -Label "$version character offhand hit helper follows the render gate"
Assert-Contains -Path $hotbarClient -Text 'SlotHit offhandHit = screen.characterOffhandSlotAt(this, mouseX, mouseY);' -Label "$version character window hits offhand"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_WINDOW_WIDTH = 176;' -Label "$version character uses vanilla inventory width"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_BOTTOM_PADDING = 4;' -Label "$version character leaves a bottom margin"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_WINDOW_HEIGHT = TOP_BAR_HEIGHT + 82 + CHARACTER_BOTTOM_PADDING;' -Label "$version character trims removed stats area"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_OFFHAND_X = 77;' -Label "$version character offhand uses vanilla X"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_OFFHAND_Y = 62;' -Label "$version character offhand uses vanilla Y"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_CRAFT_X = 98;' -Label "$version character crafting grid uses vanilla X"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_CRAFT_Y = 18;' -Label "$version character crafting grid uses vanilla Y"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_CRAFT_RESULT_X = 154;' -Label "$version character result uses vanilla X"
Assert-Contains -Path $hotbarClient -Text 'private static final int CHARACTER_CRAFT_RESULT_Y = 28;' -Label "$version character result uses vanilla Y"
Assert-Contains -Path $hotbarClient -Text 'textures/gui/character_crafting_arrow.png' -Label "$version character uses editable compact arrow"
Assert-NotContains -Path $hotbarClient -Text 'renderCharacterStats(' -Label "$version character removes stats text"

Assert-JavaMethodMatches -Path $hotbarClient -SignaturePattern 'private static int creativeWindowHeight\(\)' -Pattern 'int hotbarHeight\s*=\s*workspaceInventoryHud\(\)\s*\?\s*INVENTORY_HOTBAR_RESERVED_HEIGHT\s*:\s*0;\s*return TOP_BAR_HEIGHT\s*\+\s*CREATIVE_CONTENT_MARGIN\s*\*\s*2\s*\+\s*CREATIVE_CONTENT_HEIGHT\s*\+\s*hotbarHeight;' -Label "$version creative window conditionally reserves hotbar footer"
Assert-Matches -Path $hotbarClient -Pattern '(?s)else if \(kind == WindowKind\.CREATIVE\).{0,500}creativeWindowWidth\(\).{0,200}creativeWindowHeight\(\)' -Label "$version new creative window uses hotbar-aware fixed size"
Assert-Contains -Path $hotbarClient -Text 'case CREATIVE -> DesktopWindowSize.of(creativeWindowWidth(), creativeWindowHeight());' -Label "$version creative default size uses hotbar-aware height"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private DesktopWindowSize defaultInventoryPlacementAnchorSize\(WindowKind inventoryKind\).{0,500}DesktopWindowSize\.of\(creativeWindowWidth\(\), creativeWindowHeight\(\)\)' -Label "$version creative placement anchor uses hotbar-aware height"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private void forceFixedWindowSize\(InventoryWindow window\).{0,400}WindowKind\.CREATIVE.{0,300}creativeWindowWidth\(\).{0,200}creativeWindowHeight\(\)' -Label "$version restored creative windows cannot retain stale height"
Assert-Matches -Path $hotbarClient -Pattern '(?s)public void refreshInventoryWindowLayout\(\).{0,700}WindowKind\.CREATIVE.{0,300}forceFixedWindowSize.{0,200}clampWindowIntoDesktop' -Label "$version live creative window follows config layout changes"
Assert-Matches -Path $hotbarConfigScreen -Pattern '(?s)boolean \w+ = SaltsInventoryConfig\.get\(\)\.returnHotbarToInventory;.{0,300}config\.returnHotbarToInventory = value.{0,300}refreshInventoryWindowLayout\(\w+\)' -Label "$version hotbar toggle preserves the previous footer state"
Assert-Matches -Path $hotbarClient -Pattern '(?s)public void refreshInventoryWindowLayout\(boolean \w+\).{0,500}int \w*[Dd]elta = \w+ - previousReservedHeight;.{0,1200}window\.height = clamp\(window\.height \+ \w*[Dd]elta, minHeight, maxHeight\)' -Label "$version live inventory toggle adds and removes only the footer height"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private void renderCreativeWindow\([^)]*\).{0,1000}renderCreativeInventoryTab\(.{0,400}renderCreativeCatalogTab\(.{0,300}renderCreativeHotbar\(' -Label "$version creative hotbar renders after every tab body"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private @Nullable SlotHit creativeHotbarSlotAt\([^)]*\).{0,1400}usesInventoryWindowHotbar\(\).{0,700}hotbarSlots\(\).{0,700}DesktopPackets\.PLAYER_MENU_SESSION' -Label "$version creative hotbar uses real player slots"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private boolean creativeMouseClicked\([^)]*\).{0,1800}creativeHotbarSlotAt\(.{0,400}handleSlotMouseClicked\(hotbarHit.{0,500}CreativeModeTab selectedTab' -Label "$version creative hotbar clicks work before tab-specific handling"
Assert-Matches -Path $hotbarClient -Pattern '(?s)this\.kind == WindowKind\.CREATIVE.{0,400}creativeHotbarSlotAt\(.{0,300}creativeInventorySlotAt\(' -Label "$version creative hover and drag paths prioritize the hotbar on every tab"
Assert-Matches -Path $hotbarClient -Pattern '(?s)this\.kind == WindowKind\.CREATIVE.{0,400}creativeInventorySlotAt\(.{0,200}else if \(this\.kind == WindowKind\.CHARACTER\)' -Label "$version non-character windows cannot hit character slots"
Assert-Contains -Path $hotbarClient -Text 'return window.x + (window.width - INVENTORY_HOTBAR_WIDTH) / 2;' -Label "$version creative hotbar is horizontally centered"
Assert-Contains -Path $hotbarClient -Text 'return window.y + window.height - CREATIVE_CONTENT_MARGIN - SLOT_SIZE;' -Label "$version creative hotbar stays at window bottom"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private void renderCreativeInventoryTab\([^)]*\).{0,1400}creativeInventoryGridLayout\(\).{0,700}window\.creativeScrollRow \* CREATIVE_GRID_COLUMNS.{0,700}CREATIVE_GRID_COLUMNS \* CREATIVE_GRID_ROWS' -Label "$version expanded creative inventory is constrained to the five-row viewport"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private @Nullable SlotHit creativeInventorySlotAt\([^)]*\).{0,1500}creativeInventoryGridLayout\(\).{0,700}window\.creativeScrollRow \* CREATIVE_GRID_COLUMNS.{0,700}CREATIVE_GRID_COLUMNS \* CREATIVE_GRID_ROWS' -Label "$version creative inventory hit testing follows the visible scroll viewport"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private void renderCreativeInventoryScrollbar\([^)]*CreativeGridLayout layout\).{0,1200}CREATIVE_SCROLLER_SPRITE.{0,500}CREATIVE_INVENTORY_SCROLLBAR_TRACK_HEIGHT' -Label "$version expanded creative inventory scrollbar is active"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private @Nullable InventoryIncreaseButtonRect creativeIncreaseInventoryButtonRect\([^)]*\).{0,1200}creativeInventoryGridLayout\(\).{0,500}buttonIndex - window\.creativeScrollRow \* CREATIVE_GRID_COLUMNS' -Label "$version creative expansion button follows the inventory scroll viewport"

Assert-Matches -Path $hotbarClient -Pattern '(?s)(?:usesInventoryWindowHotbar\(\).{0,500}renderDesktopHotbarAffordances|renderDesktopHotbarAffordances.{0,500}usesInventoryWindowHotbar\(\))' -Label "$version desktop HUD hotbar affordances gated"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private @Nullable SlotHit detachedHudSlotAt\(.{0,160}usesInventoryWindowHotbar\(\).{0,60}return null' -Label "$version detached HUD hotbar/offhand hits gated together"
Assert-Matches -Path $hotbarClient -Pattern '(?s)private @Nullable Slot detachedHudSlot\(.{0,160}DesktopHudSlot.Kind.OFFHAND.{0,60}this.offhandSlot\(\)' -Label "$version detached HUD slot adapter retains offhand routing"
}

$rootBuildScript = Join-Path $RepoRoot 'build.gradle.kts'
$settingsScript = Join-Path $RepoRoot 'settings.gradle.kts'
Assert-Contains -Path $rootBuildScript -Text 'version = "0.1.7"' -Label 'Core release version is 0.1.7'
Assert-Contains -Path $rootBuildScript -Text 'org.jspecify:jspecify:1.0.0' -Label 'JSpecify is an explicit compile-only dependency'
Assert-Contains -Path $rootBuildScript -Text '"**/compat/rei/SaltsReiClientPlugin.java"' -Label 'non-Fabric loaders exclude the Fabric REI entrypoint'
Assert-NotContains -Path $rootBuildScript -Text '"**/compat/rei/**"' -Label 'non-Fabric loaders retain shared REI runtime support'
Assert-Contains -Path $rootBuildScript -Text '"**/compat/emi/SaltsEmiClientPlugin.java"' -Label 'non-Fabric loaders exclude the Fabric EMI entrypoint'
Assert-Contains -Path $rootBuildScript -Text 'val includeEmiRuntime' -Label 'EMI development runtime is opt-in'
Assert-Contains -Path $rootBuildScript -Text '"1.21.1" to "1.1.24+1.21.1"' -Label 'EMI dependency is pinned for 1.21.1'
Assert-NotContains -Path $rootBuildScript -Text '"--mixin.config", "salts_inventory_update.mixins.json"' -Label 'development runs do not duplicate the loader-supplied mixin config'
Assert-Contains -Path $settingsScript -Text 'id("dev.prism.settings") version "0.7.1"' -Label 'Prism settings plugin version is reproducibly pinned'

$sophisticatedTargets = @(
    @{ Version = '1.20.1'; Loader = 'forge'; Metadata = 'mods.toml'; OptionalMarker = 'mandatory = false' },
    @{ Version = '1.21.1'; Loader = 'neoforge'; Metadata = 'neoforge.mods.toml'; OptionalMarker = 'type = "optional"' },
    @{ Version = '1.21.11'; Loader = 'neoforge'; Metadata = 'neoforge.mods.toml'; OptionalMarker = 'type = "optional"' },
    @{ Version = '26.1.2'; Loader = 'neoforge'; Metadata = 'neoforge.mods.toml'; OptionalMarker = 'type = "optional"' },
    @{ Version = '26.2'; Loader = 'neoforge'; Metadata = 'neoforge.mods.toml'; OptionalMarker = 'type = "optional"' },
    @{ Version = '26.3'; Loader = 'neoforge'; Metadata = 'neoforge.mods.toml'; OptionalMarker = 'type = "optional"' }
)

foreach ($target in $sophisticatedTargets) {
    $version = $target.Version
    $loader = $target.Loader
    $label = "$version $loader"
    $nonFabricRoot = Join-Path $RepoRoot "compatibility\versions\$version\$loader"
    $fabricRoot = Join-Path $RepoRoot "versions\$version\fabric"
    $mixinConfigPath = Join-Path $nonFabricRoot 'src\main\resources\salts_inventory_compat.sophisticated.mixins.json'
    $metadataPath = Join-Path $nonFabricRoot "src\main\resources\META-INF\$($target.Metadata)"
    $fabricMetadataPath = Join-Path $fabricRoot 'src\main\resources\fabric.mod.json'
    $compatRoot = Join-Path $nonFabricRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated'
    $mixinRoot = Join-Path $compatRoot 'mixin'
    $fabricCompatRoot = Join-Path $fabricRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated'

    Assert-File -Path $mixinConfigPath -Label "$label Sophisticated mixin config" | Out-Null
    Assert-File -Path (Join-Path $compatRoot 'SophisticatedCompatBootstrap.java') -Label "$label guarded Sophisticated bootstrap" | Out-Null
    Assert-File -Path (Join-Path $compatRoot 'client\SophisticatedHostedScreenDefinition.java') -Label "$label Salt-native Sophisticated host" | Out-Null
    if ($version -eq '1.20.1') {
        $legacyOpenersMixin = Join-Path $mixinRoot 'SophisticatedStorageOpenersMixin.java'
        Assert-Matches -Path $legacyOpenersMixin -Pattern '(?s)@ModifyArg\(.{0,300}method = "getOpenCount".{0,700}Level;getEntities.{0,500}index = 2.{0,1000}nativeOwnership\.test\(player\).{0,500}hasOpenSessionMatching' -Label '1.20.1 Forge augments the legacy opener predicate instead of redirecting its invokedynamic method reference'
    }
    Assert-Contains -Path $metadataPath -Text 'config = "${mod_id}.sophisticated.mixins.json"' -Label "$label registers its Sophisticated mixin config"
    foreach ($modId in @('sophisticatedcore', 'sophisticatedbackpacks', 'sophisticatedstorage')) {
        Assert-Matches -Path $metadataPath -Pattern "(?s)modId = `"$modId`".{0,100}$([regex]::Escape($target.OptionalMarker))" -Label "$label keeps $modId optional"
    }
    Assert-NotContains -Path $fabricMetadataPath -Text 'sophisticated' -Label "$version Fabric metadata remains free of Sophisticated integration"
    if (Test-Path -LiteralPath $fabricCompatRoot) {
        Add-Failure "$version Fabric unexpectedly contains a Sophisticated compatibility source tree: $fabricCompatRoot"
    } else {
        Write-Host "PASS $version Fabric contains no Sophisticated compatibility source tree" -ForegroundColor Green
    }

    if ((Test-Path -LiteralPath $mixinConfigPath -PathType Leaf) -and (Test-Path -LiteralPath $mixinRoot -PathType Container)) {
        $targetMixinConfig = Get-Content -LiteralPath $mixinConfigPath -Raw | ConvertFrom-Json
        $registered = @($targetMixinConfig.mixins) + @($targetMixinConfig.client) + @($targetMixinConfig.server)
        # Include the shared mixins compiled by gradle/compatibility.gradle for this target.
        $sharedRoots = @('sophisticated-decoration/src/main')
        if ($version -notin @('1.20.1', '1.21.1')) {
            $sharedRoots += 'sophisticated-decoration/src/named'
            $rotation = if ($version -in @('1.21.11', '26.1.2')) { 'parentRotation' } else { 'manualRotation' }
            $sharedRoots += "sophisticated-decoration/src/$rotation"
        }
        if ($version -in @('26.1.2', '26.2', '26.3')) { $sharedRoots += 'sophisticated-mobile/src/modern' }
        $roots = @($mixinRoot)
        foreach ($shared in $sharedRoots) {
            $roots += Join-Path $RepoRoot "compatibility/$shared/java/com/salts_inventory_update/compat/sophisticated/mixin"
        }
        $declared = foreach ($root in $roots) {
            if (-not (Test-Path -LiteralPath $root -PathType Container)) {
                Add-Failure "$label missing mixin source directory $root"
                continue
            }
            Get-ChildItem -LiteralPath $root -Recurse -Filter '*.java' -File |
                Where-Object { (Get-Content -LiteralPath $_.FullName -Raw).Contains('@Mixin') } |
                ForEach-Object { Get-MixinClassName -Root $root -Source $_.FullName }
        }
        foreach ($duplicate in ($declared | Group-Object | Where-Object { $_.Count -gt 1 })) {
            Add-Failure "$label duplicate Sophisticated mixin source $($duplicate.Name)"
        }
        $missing = @($declared | Where-Object { $_ -notin $registered })
        $stale = @($registered | Where-Object { $_ -notin $declared })
        $duplicates = @($registered | Group-Object | Where-Object { $_.Count -ne 1 } | ForEach-Object { $_.Name })
        if ($missing.Count -gt 0) {
            Add-Failure "$label Sophisticated mixin classes are not registered: $($missing -join ', ')"
        } elseif ($stale.Count -gt 0) {
            Add-Failure "$label Sophisticated mixin config has missing classes: $($stale -join ', ')"
        } elseif ($duplicates.Count -gt 0) {
            Add-Failure "$label Sophisticated mixin classes are registered more than once: $($duplicates -join ', ')"
        } else {
            Write-Host "PASS $label every Sophisticated mixin class is registered exactly once" -ForegroundColor Green
        }
    }
}

$sophisticatedNeoForgeRoot = Join-Path $RepoRoot 'compatibility\versions\26.2\neoforge'
$sophisticatedFabricRoot = Join-Path $RepoRoot 'versions\26.2\fabric'
$sophisticatedMixinConfig = Join-Path $sophisticatedNeoForgeRoot 'src\main\resources\salts_inventory_compat.sophisticated.mixins.json'
$sophisticatedNeoForgeMetadata = Join-Path $sophisticatedNeoForgeRoot 'src\main\resources\META-INF\neoforge.mods.toml'
$sophisticatedFabricMetadata = Join-Path $sophisticatedFabricRoot 'src\main\resources\fabric.mod.json'
$sophisticatedHostedDefinition = Join-Path $sophisticatedNeoForgeRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated\client\SophisticatedHostedScreenDefinition.java'
$sophisticatedMixinRoot = Join-Path $sophisticatedNeoForgeRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated\mixin'
$sophisticatedCraftingTabMixin = Join-Path $sophisticatedMixinRoot 'CraftingUpgradeTabMixin.java'
$sophisticatedBlockConverterMixin = Join-Path $sophisticatedMixinRoot 'BlockConverterRecipeControlMixin.java'
$sophisticatedSearchBoxMixin = Join-Path $sophisticatedMixinRoot 'SearchBoxMixin.java'
$sophisticatedGuiHelperTabBackgroundMixin = Join-Path $sophisticatedMixinRoot 'GuiHelperTabBackgroundMixin.java'
$sophisticatedBackpackContextAccessor = Join-Path $sophisticatedMixinRoot 'BackpackContextItemAccessor.java'
$sophisticatedServerItemLockMixin = Join-Path $sophisticatedMixinRoot 'ServerGamePacketListenerItemLockMixin.java'
$sophisticatedStorageOpenersMixin = Join-Path $sophisticatedMixinRoot 'SophisticatedStorageOpenersMixin.java'
$sophisticatedMixinPlugin = Join-Path $sophisticatedMixinRoot 'SophisticatedMixinPlugin.java'
$sophisticatedBackpackItemLocks = Join-Path $sophisticatedNeoForgeRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated\SophisticatedBackpackItemLocks.java'
$sophisticatedBackpacksCompat = Join-Path $sophisticatedNeoForgeRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated\SophisticatedBackpacksCompat.java'
$desktopItemSourceLocks = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\internal\desktop\DesktopItemSourceLocks.java'
$desktopContainerClient = Join-Path $sophisticatedFabricRoot 'src\main\java\com\salts_inventory_update\client\DesktopContainerClient.java'
$desktopContainerSession = Join-Path $sophisticatedFabricRoot 'src\main\java\com\salts_inventory_update\client\DesktopContainerSession.java'
$desktopInventoryScreen = Join-Path $sophisticatedFabricRoot 'src\main\java\com\salts_inventory_update\client\InventoryDesktopScreen.java'
$internalDesktopWindowDefinition = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\api\client\desktop\DesktopWindowPresentation.java'
$internalDesktopWindowRegion = Join-Path $RepoRoot 'versions\common\src\main\java\com\salts_inventory_update\api\client\desktop\DesktopWindowRegion.java'
$desktopMenuSlots = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\api\desktop\DesktopMenuBindings.java'
$desktopContainerSessions = Join-Path $sophisticatedFabricRoot 'src\main\java\com\salts_inventory_update\server\DesktopContainerSessions.java'
$legacyDesktopContainerSessions = Join-Path $RepoRoot 'versions\1.20.1\fabric\src\main\java\com\salts_inventory_update\server\DesktopContainerSessions.java'
$desktopPackets = Join-Path $sophisticatedFabricRoot 'src\main\java\com\salts_inventory_update\network\DesktopPackets.java'
$sophisticatedCoreCompat = Join-Path $sophisticatedNeoForgeRoot 'src\main\java\com\salts_inventory_update\compat\sophisticated\SophisticatedCoreCompat.java'
Assert-File -Path $sophisticatedMixinConfig -Label '26.2 NeoForge Sophisticated mixin config' | Out-Null
Assert-Contains -Path $sophisticatedNeoForgeMetadata -Text 'config = "${mod_id}.sophisticated.mixins.json"' -Label '26.2 NeoForge registers its Sophisticated mixin config'
Assert-NotContains -Path $sophisticatedFabricMetadata -Text 'sophisticated' -Label '26.2 Fabric metadata remains free of Sophisticated integration'
Assert-Matches -Path $rootBuildScript -Pattern '(?s)if \(compatibilityModule && minecraftVersion != null && name in setOf\("forge", "neoforge"\)\).{0,1800}compileOnly' -Label 'Sophisticated dependencies are scoped to every Forge and NeoForge target'
Assert-Matches -Path $rootBuildScript -Pattern '(?s)name == "forge" && minecraftVersion == "1\.20\.1".{0,1800}sophisticatedForgeRuntimeNamed.{0,900}attribute\(mappingsAttribute, namedMappings\).{0,1200}classpath \+= files\(sophisticatedForgeRuntimeNamed\)' -Label '1.20.1 Forge development runtime remaps Sophisticated production jars to named mappings'
Assert-Matches -Path $rootBuildScript -Pattern '(?s)runTask\.workingDir.{0,200}resolve\("mods"\).{0,500}file\.name\.startsWith\("jei-"\).{0,600}project\.delete\(staleJeiJars\).{0,500}managed by -PincludeJeiRuntime' -Label 'development runs remove stale JEI jars before applying the managed JEI runtime option'
Assert-Matches -Path $rootBuildScript -Pattern '(?s)jeiVersions = mapOf\([^)]*"1\.21\.1" to "19\.69\.0\.457"' -Label 'Sophisticated 1.21.1 uses the updated shared JEI pin'
# Native sidebar controls require the implementation JAR used by each packaged client.
# Check both loaders against the independent release pins and keep the Sophisticated floors.
$jeiFloors = @{ '26.3' = '31.7.0.40'; '26.2' = '30.7.0.39'; '1.21.11' = '27.13.0.43' }
$browserTargets = Get-Content -LiteralPath (Join-Path $RepoRoot 'compatibility/coverage-targets.json') -Raw | ConvertFrom-Json
foreach ($browserTarget in $browserTargets.targets) {
    $game = $browserTarget.minecraft
    $browserLoader = $browserTarget.loader
    $pin = $browserTarget.integrations.jei.version
    if (!$pin -or ($browserLoader -eq 'neoforge' -and $jeiFloors.ContainsKey($game) -and [version]$pin -lt [version]$jeiFloors[$game])) {
        Add-Failure "Missing or insufficient JEI version for $game $browserLoader"
        continue
    }
    $entry = [regex]::Escape('"' + $game + '" to "' + $pin + '"')
    Assert-Matches -Path $rootBuildScript -Pattern ('(?s)val jeiVersions = mapOf\([^)]*' + $entry) -Label "$game $browserLoader compiles against its packaged JEI $pin"
}
Assert-Contains -Path $rootBuildScript -Text 'val jeiVersion = jeiVersions[minecraftVersion]' -Label 'JEI resolves the version selected for this game'
Assert-Contains -Path $rootBuildScript -Text 'val jeiGame = if (minecraftVersion == "26.4") "26.4.1" else minecraftVersion' -Label 'Only the dual-patch 26.4 build uses the 26.4.1 JEI coordinate'
Assert-Contains -Path $rootBuildScript -Text 'dependencies.add(apiConfiguration, "mezz.jei:jei-$jeiGame-$jeiLoader:$resolvedJeiVersion@jar")' -Label 'JEI sidebar controllers use the loader implementation artifact'
Assert-Count -Path $rootBuildScript -Text '"mezz.jei:jei-$jeiGame-$jeiLoader:$resolvedJeiVersion"' -Expected 2 -Label 'JEI Forge and standard development runtimes use the same game and loader as compilation'
Assert-Matches -Path $legacyDesktopContainerSessions -Pattern '(?s)SessionSynchronizer synchronizer = new SessionSynchronizer\(player, session\).{0,400}DesktopSynchronizerOverride\.run\(\s*synchronizer,.{0,250}session\.menu\.setSynchronizer\(synchronizer\)' -Label '1.20.1 preserves the detached Salt synchronizer while Sophisticated initializes high-stack synchronization'
Assert-Contains -Path $legacyDesktopContainerSessions -Text 'SessionSynchronizer implements ContainerSynchronizer, DesktopSessionSynchronizer' -Label '1.20.1 detached synchronizer carries the preservation marker consumed by Sophisticated mixins'
Assert-Contains -Path (Join-Path $RepoRoot 'tools\verify-module-boundaries.py') -Text 'sophisticated.mixins' -Label 'release verification isolates Sophisticated mixins from core'
Assert-NotMatches -Path $sophisticatedHostedDefinition -Pattern '(?m)^\s*(?!//).*\.\s*extract(?:Background|Contents)\s*\(' -Label 'Sophisticated host does not invoke whole-screen rendering'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)translateDetachedTabChildren\(composite, dx, dy\).{0,1800}attachedChildren\.contains\(child\).{0,400}child\.setPosition\(new Position\(child\.getX\(\) \+ dx, child\.getY\(\) \+ dy\)\)' -Label 'Sophisticated closed-tab controls follow hosted window movement exactly once'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)tab instanceof SophisticatedHostedPositionAccess positionAccess.{0,300}positionAccess\.salts_inventory_update\$translateHostedPosition\(dx, dy\).{0,700}child instanceof SophisticatedHostedPositionAccess positionAccess.{0,300}positionAccess\.salts_inventory_update\$translateHostedPosition\(dx, dy\)' -Label 'Sophisticated cached tab geometry receives each nonzero hosted movement delta'
Assert-Matches -Path $sophisticatedCraftingTabMixin -Pattern '(?s)resultListPositionDimensions = Pair\.of\(.{0,300}topLeft\.x\(\) \+ dx, topLeft\.y\(\) \+ dy.{0,500}resultChoicePositions\.set\(index, new Position\(choice\.x\(\) \+ dx, choice\.y\(\) \+ dy\)\)' -Label 'Sophisticated crafting result-choice geometry follows its hosted tab'
Assert-Matches -Path $sophisticatedBlockConverterMixin -Pattern 'browseButton\.setPosition\(new Position\(browseButton\.getX\(\) \+ dx, browseButton\.getY\(\) \+ dy\)\)' -Label 'Sophisticated block-converter browse button follows its hosted control'
Assert-Matches -Path $sophisticatedSearchBoxMixin -Pattern '(?s)@Invoker\("isExpandedOrFocused"\).{0,300}salts_inventory_update\$isExpandedOrFocused\(\).{0,1200}@ModifyArg\(.{0,900}new Position\(this\.salts_inventory_update\$hostedX, nativePosition\.y\(\)\)' -Label 'Sophisticated hosted search uses native expansion state while expanding right from Salt content'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)WidgetBase\[\] controls = \{\s*components\.sortMode\(\),\s*components\.sort\(\),\s*components\.transferToStorage\(\),\s*components\.transferToInventory\(\).{0,700}widget\.setVisible\(!searchExpanded\).{0,300}setWidgetPosition\(widget, HIDDEN_SLOT, HIDDEN_SLOT\)' -Label 'Sophisticated standard toolbar is compact and hides non-search controls for the full native search expansion'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)gridY = standardToolbarY\(context\) \+ TOOLBAR_HEIGHT \+ TOOLBAR_GAP.{0,300}context\.contentHeight\(\) \+ STANDARD_HEADER_RAISE' -Label 'Sophisticated standard toolbar and grid consume Salt top padding'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)standardToolbarY\(DesktopWindowContext<\?, \?> context\).{0,200}context\.contentY\(\) - STANDARD_HEADER_RAISE.{0,300}standardContentHeight\(int rows\).{0,200}rows \* SLOT - STANDARD_HEADER_RAISE' -Label 'Sophisticated standard snap sizing preserves row counts after raising the body'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)visibleRows = defaultVisibleRows\(context, rows\).{0,300}standardContentWidth\(columns, rows > visibleRows, inventoryControlWidth\)' -Label 'Sophisticated standard windows initially expose every row that fits on the desktop'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)int storageSlotCount = context\.model\(\) instanceof StorageContainerMenuBase<\?> storage\s*\? allStorageSlots\(context\.state\(\), storage\)\.size\(\).{0,900}int rows = Math\.min\(requestedRows, Math\.max\(MIN_VISIBLE_ROWS, totalRows\)\).{0,250}standardContentWidth\(columns, scrolling, inventoryControlWidth\)' -Label 'Sophisticated resize snapping uses the unfiltered inventory, removes unused rows, and reserves width only for an active scrollbar'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '\(scrolling \? SCROLLBAR_RESERVE : 0\)' -Label 'Sophisticated standard width has no permanent empty scrollbar gutter'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'private static final int STANDARD_MIN_CONTENT_WIDTH = 9 * SLOT;' -Label 'Sophisticated compact standard width is the exact nine-column hosted grid'
Assert-JavaMethodMatches -Path $sophisticatedHostedDefinition -SignaturePattern 'public @Nullable DesktopWindowSize desiredWindowSize\(DesktopWindowContext<\?, \?> context\)' -Pattern '(?s)legacyScrollbarGutterMigrationPending.*obsoleteScrollbarGutter = unusedWidth == SCROLLBAR_RESERVE.*duplicatedNativeMargins = occupiedContentWidth == STANDARD_MIN_CONTENT_WIDTH.*if \(\(obsoleteScrollbarGutter \|\| duplicatedNativeMargins\).*context\.contentWidth\(\) - unusedWidth >= STANDARD_MIN_CONTENT_WIDTH.*context\.windowWidth\(\) - unusedWidth' -Label 'Sophisticated existing compact windows discard obsolete scrollbar and doubled-native-margin width only'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'return saltSize(columns * SLOT, rows * SLOT);' -Label 'Sophisticated regular settings defaults fit their exact grid'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)this\.kind == LayoutKind\.LIMITED_BARREL_SETTINGS.{0,180}return saltSize\(MIN_CONTENT_WIDTH, 92\)' -Label 'Sophisticated limited settings defaults retain specialized space'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)kind == LayoutKind\.LIMITED_BARREL_SETTINGS.{0,150}contentHeight = 92.{0,250}kind == LayoutKind\.SETTINGS.{0,450}contentWidth = Math\.max\(1, settings\.getSlotsOnLine\(\)\) \* SLOT;\s*contentHeight = rows \* SLOT' -Label 'Sophisticated fixed settings size removes native side margins and template footer without clipping limited barrels'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)salts_inventory_update\$setPosition\(\s*itemX - state\.screen\.getLeftPos\(\),\s*itemY - state\.screen\.getTopPos\(\).{0,700}new Rect2i\(itemX - 1, itemY - 1, SLOT, SLOT\)' -Label 'Sophisticated hosted slots use one canonical item origin and an 18-pixel frame offset by minus one'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern 'slotHighlight\(placed\.itemX, placed\.itemY\)' -Label 'Sophisticated slot highlights use the canonical item origin'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern 'DesktopSlotHit\.of\(slotId, placed\.itemX, placed\.itemY\)' -Label 'Sophisticated desktop slot hits expose the canonical item origin'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern 'slotBackground\(placed\.itemX, placed\.itemY\)' -Label 'Sophisticated Salt slot backgrounds use the canonical item origin'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)state\.screen\.getLeftPos\(\) \+ slot\.x \+ sideMoveDx,\s*state\.screen\.getTopPos\(\) \+ slot\.y \+ sideMoveDy,\s*SlotGroup\.PANEL' -Label 'Sophisticated panel slots retain the native item origin while following their hosted tab'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern 'nativeGridX = state\.screen\.getLeftPos\(\) \+ NATIVE_STORAGE_X \+ 1' -Label 'Sophisticated fallback slots translate from the native item origin rather than its background origin'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)PlacedSlot placed = interactiveSlotAt\(state, layout, event\.x\(\), event\.y\(\)\);\s*if \(placed != null\s*&& !this\.kind\.settings\(\)\s*&& !replacesSlot\(state\.access, placed\.slot\)\) \{.{0,150}return false;' -Label 'Sophisticated mapped panel slots fall through to authenticated Salt click and quick-craft handling'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)private static @Nullable PlacedSlot interactiveSlotAt\(.{0,500}components\.modal\(\) != null.{0,500}!tabs\.slotIsNotCoveredAt\(placed\.slot, mouseX, mouseY\)' -Label 'Sophisticated native overlays retain input ownership over hosted panel slots'
Assert-NotContains -Path $sophisticatedHostedDefinition -Text 'placed.group != SlotGroup.PANEL' -Label 'Sophisticated panel slots are not intercepted by native screen pointer capture'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)renderBehindFrame\(DesktopRenderContext<\?, \?> context\).{0,1000}upgradeRailFrame\(.{0,500}context\.windowNineSlice\(\s*SALT_WINDOW_TEXTURE' -Label 'Sophisticated upgrade rail reuses the Salt window texture below the main frame'
$sharedBackpacks = Join-Path $RepoRoot 'compatibility/sophisticated-backpacks/src/main/java/com/salts_inventory_update/compat/sophisticated'
$rail = Join-Path $sharedBackpacks 'client/SophisticatedUpgradeRail.java'
Assert-Contains -Path $rail -Text 'return top + row * (SLOT + GAP);' -Label 'Sophisticated rail includes the gap in every row stride'
Assert-Contains -Path $rail -Text 'return rowY(top, row) + (SLOT - height) / 2;' -Label 'Sophisticated enable switches are centered on the shared rail row'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'SophisticatedUpgradeRail.rowY(top, index) + 1, SlotGroup.UPGRADE' -Label 'Sophisticated upgrade slots use the spaced rail row'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)SophisticatedUpgradeRail\.nativeRow\(state\.screen\.getTopPos\(\), widget\.getY\(\)\).*?SophisticatedUpgradeRail\.switchY\(toolbarY, row, upgradeSwitch\.getHeight\(\)\)' -Label 'Sophisticated enable switches map native indices to the spaced rail row'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)upgradeRailFrame\(context, placed, components\.upgradeSwitches\(\)\).{0,200}result\.add\(leftRail\).{0,3000}frameRight = context\.windowX\(\) \+ UPGRADE_RAIL_FRAME_OVERLAP' -Label 'Sophisticated upgrade rail shell tucks beneath the main frame and participates in external-region clamping'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'context.windowX() - template.getWidth(),' -Label 'Sophisticated native template controls move to the left of the Salt window'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)settingsTemplateRailFrame\(.{0,1200}frameRight = context\.windowX\(\) \+ UPGRADE_RAIL_FRAME_OVERLAP' -Label 'Sophisticated settings template shell tucks beneath the main frame'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'visual.add(leftRailFrame);' -Label 'Sophisticated settings rail participates in hosted visual coverage'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)renderBehindFrame\(DesktopRenderContext<\?, \?> context\).{0,1800}for \(Rect2i rightTabFrame : rightTabFrames\(context, sideTabs\)\).{0,500}context\.windowNineSlice\(\s*SALT_WINDOW_TEXTURE.{0,700}withSaltTabBackgrounds\(\(\) ->\s*sideTabs\.extractRenderState' -Label 'Sophisticated right tabs render on individual Salt frames below the main frame'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)rightTabFrames\(.{0,1500}tabs\.children\(\).{0,500}isVisibleBesideOpenTab\(tab, openTab\).{0,500}openTab\.getTabRectangle\(\).{0,200}frames::add' -Label 'Sophisticated right tabs receive one visible frame each with the expanded tab painted last'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)rightTabFrame\(DesktopWindowContext<\?, \?> context, Rect2i tab\).{0,500}frameX = context\.windowX\(\) \+ context\.windowWidth\(\) - UPGRADE_RAIL_FRAME_OVERLAP.{0,300}frameRight = tab\.getX\(\) \+ tab\.getWidth\(\)' -Label 'Each Sophisticated right tab frame fits its native icon width and tucks beneath the main window'
Assert-Count -Path $sophisticatedHostedDefinition -Text 'rightTabFrames(context,' -Expected 3 -Label 'Sophisticated individual right tab frames participate in rendering, coverage, and clamping'
Assert-Matches -Path $sophisticatedGuiHelperTabBackgroundMixin -Pattern '(?s)@Mixin\(value = GuiHelper\.class, remap = false\).{0,600}@Inject\(method = "renderTabBackground".{0,500}useSaltTabBackgrounds\(\).{0,100}ci\.cancel\(\)' -Label 'Sophisticated native tab plates are replaced only during Salt-hosted tab rendering'
Assert-NotContains -Path $sophisticatedHostedDefinition -Text 'setupSizeWithClosedTabs' -Label 'Sophisticated setup sizing does not predict disabled settings tabs from menu containers'
Assert-NotContains -Path $sophisticatedHostedDefinition -Text 'closedSideTabCount' -Label 'Sophisticated tab height is derived only from initialized visible tab children'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)minSize\(DesktopWindowContext<T, State> context\).{0,500}sizeWithClosedTabs\(context, context\.state\(\), base\)' -Label 'Sophisticated resize minimum applies the closed side-tab height floor'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)sizeWithClosedTabs\(.{0,900}tabs\.children\(\).{0,500}tabTop = \(state\.kind == LayoutKind\.STANDARD \? standardToolbarY\(context\) : context\.contentY\(\)\)\s*- context\.windowY\(\).{0,300}\(tabCount - 1\) \* RIGHT_TAB_STRIDE \+ Tab\.DEFAULT_HEIGHT' -Label 'Sophisticated closed-tab height uses actual hosted content offsets in main and settings windows'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)desiredSizeWithClosedTabs\(.{0,800}adjusted\.height\(\) > context\.windowHeight\(\)' -Label 'Sophisticated undersized restored windows grow to their closed tab rail without following open panels'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'DesktopWindowRegion.transientVisualAndInteractive(' -Label 'Sophisticated transient template fields remain interactive without constraining the window'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'state.nativePointerOwner = consumed ? templateTarget : null;' -Label 'Sophisticated detached template controls capture their pointer owner'
Assert-Contains -Path $sophisticatedHostedDefinition -Text 'pointerOwner.mouseDragged(event, dx, dy)' -Label 'Sophisticated detached template controls retain pointer ownership while dragging'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)updateTooltipState\(.{0,1000}!active \|\| layout == null \|\| !layout\.containsVisual\(mouseX, mouseY\).{0,150}dismissTemplateInputs\(state\)' -Label 'Sophisticated template fields release focus whenever their native tooltip pass is inactive'
Assert-Matches -Path $sophisticatedHostedDefinition -Pattern '(?s)dismissTemplateInputs\(State state\).{0,900}textBox\.setVisible\(false\).{0,150}textBox\.setFocused\(false\).{0,700}state\.screen\.setFocused\(null\)' -Label 'Sophisticated transient template inputs are hidden and unfocused together'
Assert-Contains -Path $internalDesktopWindowDefinition -Text 'default void updateTooltipState(' -Label '26.2 internal hosted definitions receive tooltip activity state'
Assert-Contains -Path $internalDesktopWindowRegion -Text 'boolean constrainsWindow' -Label '26.2 internal external regions distinguish stable and transient footprints'
Assert-JavaMethodMatches -Path $desktopInventoryScreen -SignaturePattern 'private void extractHoveredTooltip\([^)]*\)' -Pattern '^\s*InventoryWindow hoveredWindow = this\.windowAt\(mouseX, mouseY\);\s*boolean tooltipEligible = this\.sharedCarried\.isEmpty\(\);\s*for \(InventoryWindow window : List\.copyOf\(this\.windows\)\) \{\s*this\.apiUpdateTooltipState\(window, mouseX, mouseY, tooltipEligible && window == hoveredWindow\);\s*\}\s*if \(this\.recipePin\.draw\(' -Label '26.2 desktop clears skipped hosted tooltip state before other tooltip early returns'
Assert-Count -Path $desktopInventoryScreen -Text '!region.constrainsWindow()' -Expected 2 -Label '26.2 transient regions do not affect placement or visible clamping bounds'
Assert-Contains -Path $desktopInventoryScreen -Text '&& region.constrainsWindow()' -Label '26.2 desktop clamps only stable hosted external regions'
Assert-Matches -Path $desktopContainerSession -Pattern '(?s)DesktopMenuBindings\.prepareSnapshot\(menu, items\);.{0,1500}menu\.initializeContents\(payload\.stateId\(\), items, payload\.carried\(\)\);.{0,500}DesktopMenuBindings\.size\(menu\).{0,700}snapshot mismatch after initialization' -Label '26.2 desktop sessions revalidate logical slot count after menu initialization'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)boolean apiInitialized = this\.initializeApiWindow\(window, apiDefinition, apiSetup\);.{0,1200}!apiInitialized.{0,900}window\.apiDefinition = null;.{0,500}window\.width = Math\.min\(defaultWindowWidth.{0,2100}this\.sessions\.remove\(transitionReplacedSession\);' -Label '26.2 hosted session transitions fall back to the reconstructed incoming menu before committing old-window removal'
foreach ($sessionVersion in @('1.20.1', '1.21.1', '1.21.11', '26.1.2', '26.2', '26.3')) {
    $sessionScreen = Join-Path $RepoRoot "versions\$sessionVersion\fabric\src\main\java\com\salts_inventory_update\client\InventoryDesktopScreen.java"
    $sessionSource = Get-Content -LiteralPath $sessionScreen -Raw
    $replacementMethod = [regex]::Match($sessionSource, '(?ms)^    private void addOrReplaceSession\([^)]*\) \{.*?(?=^    private )').Value
    if (-not $replacementMethod -or [regex]::Matches($replacementMethod, [regex]::Escape('this.sessions.add(session);')).Count -ne 1) {
        Add-Failure "$sessionVersion replacement method must register the incoming session exactly once"
    } else {
        Write-Host "PASS $sessionVersion replacement method registers the incoming session exactly once" -ForegroundColor Green
    }
    Assert-Matches -Path $sessionScreen -Pattern '(?s)this\.sessions\.add\(session\);.{0,12000}boolean apiInitialized = this\.initializeApiWindow\(window, apiDefinition, apiSetup\);' -Label "$sessionVersion registers incoming sessions before hosted initialization"
}
Assert-Contains -Path $desktopPackets -Text 'clientboundPlay().register(DesktopMutationAckPayload.TYPE, DesktopMutationAckPayload.CODEC);' -Label '26.2 registers the clientbound mutation acknowledgement'
Assert-Matches -Path $desktopPackets -Pattern '(?s)record DesktopMutationAckPayload\(.{0,300}long connectionNonce,.{0,200}long playerSessionToken,.{0,200}long mutationId,.{0,200}boolean sequenceAccepted' -Label '26.2 mutation acknowledgements carry connection, player-token, and sequence authentication'
$serializedMutationPayloads = @(
    'InventorySlotPurchasePayload',
    'DesktopClickPayload',
    'DesktopDragSlotsPayload',
    'DesktopPickupAllPayload',
    'DesktopSortWindowsPayload',
    'DesktopSortInventoryPayload',
    'DesktopQuickMoveAllPayload',
    'DesktopBundleSelectPayload',
    'DesktopQuickMovePayload',
    'DesktopButtonPayload',
    'DesktopPlaceRecipePayload',
    'DesktopRecipeHoverPayload',
    'DesktopCraftToWindowPayload',
    'DesktopCookingRecipePayload',
    'DesktopJeiTransferPayload',
    'DesktopRenamePayload',
    'DesktopCustomPayload',
    'DesktopCarriedPayload'
)
Assert-Count -Path $desktopPackets -Text 'long mutationId' -Expected ($serializedMutationPayloads.Count + 1) -Label '26.2 mutation id is carried by every direct mutator and its acknowledgement'
foreach ($mutationPayload in $serializedMutationPayloads) {
    $escapedPayload = [regex]::Escape($mutationPayload)
    Assert-Matches -Path $desktopPackets -Pattern "(?s)record $escapedPayload\(.{0,160}long mutationId,.{0,160}long playerSessionToken" -Label "26.2 $mutationPayload binds its mutation id to the player-session epoch"
}
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)private static boolean queueMutation\(.{0,1500}inFlightMutation != null.{0,1800}queued\.factory\(\)\.create\(mutationId\).{0,1500}nextMutationId = mutationId' -Label '26.2 client serializes shared-cursor mutations with dispatch-time packet construction'
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)queueMutation\("click".{0,500}SessionAuth auth = sessionAuth\(sessionId\);.{0,250}ItemStack carried = currentClientCarried\(\);.{0,500}auth\.stateId\(\)' -Label '26.2 queued clicks resolve current authentication, state, and carried stack at dispatch'
# Hover and custom payloads compute their labels. Bundle select and delayed deselect share one wire payload.
Assert-Contains -Path $desktopContainerClient -Text 'queueMutation("bundle-deselect", Set.of(sessionId)' -Label '26.2 queues bundle hover exit while selection is in flight'
Assert-Contains -Path $desktopContainerClient -Text 'ItemStack.matches(expected, slot.getItem())' -Label '26.2 verifies the queued bundle still occupies its slot'
Assert-Count -Path $desktopContainerClient -Text 'queueMutation("' -Expected ($serializedMutationPayloads.Count - 1) -Label '26.2 fixed-label mutation intents include both bundle paths'
Assert-Count -Path $desktopContainerClient -Text 'queueMutation(label,' -Expected 2 -Label '26.2 only hover and custom mutations use computed labels'
Assert-JavaMethodMatches -Path $desktopContainerClient -SignaturePattern 'private static boolean queueRecipeHover\([^)]*\)' -Pattern '(?s)return queueMutation\(label, Set\.of\(session\), mutationId -> \{.*?return new DesktopPackets\.DesktopRecipeHoverPayload\(CONNECTION\.connectionNonce\(\), mutationId,' -Label '26.2 hover dispatches through the global mutation lane'
Assert-JavaMethodMatches -Path $desktopContainerClient -SignaturePattern 'public static boolean sendCustomPayload\([^)]*\)' -Pattern '(?s)MutationPacketFactory intent = mutationId -> \{.*?return new DesktopCustomPayload\(\s*CONNECTION\.connectionNonce\(\), mutationId,.*?boolean queued = queueMutation\(label, Set\.of\(sessionId\), intent\);' -Label '26.2 custom payloads dispatch through the global mutation lane'
Assert-JavaMethodMatches -Path $desktopContainerClient -SignaturePattern 'private static boolean queueRecipeHover\(int session, long epoch, int action, int recipeIndex\)' -Pattern '(?s)return queueMutation\(label, Set\.of\(session\), mutationId ->\s*\{.*new DesktopPackets\.DesktopRecipeHoverPayload\(CONNECTION\.connectionNonce\(\), mutationId, playerSessionToken,' -Label '26.2 recipe hover mutations share the authenticated global client lane'
Assert-JavaMethodMatches -Path $desktopInventoryScreen -SignaturePattern 'private QuickMoveTarget quickMoveTarget\(SlotHit hit\)' -Pattern 'if\s*\(focusedWindow\s*!=\s*null\s*&&\s*focusedWindow\.kind\s*==\s*WindowKind\.CONTAINER\s*&&\s*focusedWindow\.session\s*!=\s*null\s*&&\s*this\.sessions\.contains\(focusedWindow\.session\)\s*&&\s*!focusedWindow\.persistentHidden\s*&&\s*focusedWindow\.session\.sessionId\(\)\s*!=\s*hit\.sessionId\(\)\)\s*\{\s*targetKind\s*=\s*DesktopPackets\.QUICK_TARGET_SESSION;\s*targetSessionId\s*=\s*focusedWindow\.session\.sessionId\(\);' -Label '26.2 cross-window quick moves target only registered visible focused sessions'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private void applyDragDistribution\((?:(?!\r?\n    private).)*List<DesktopContainerClient\.SlotTarget> targets = slots\.stream\(\)(?:(?!\r?\n    private).)*DesktopContainerClient\.dragSlots\(drag\.quickCraftType\(\), targets\)' -Label '26.2 non-legacy mixed-window drags use one authenticated cross-session batch'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private @Nullable DragDistribution activeDragPreview\((?:(?!\r?\n    private).)*this\.dragDistribution\.size\(\) == 0' -Label '26.2 an activated drag preview remains visible while revisiting its targets'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)public void texturelessSlot\((?:(?!\r?\n        @Override).)*DragSlotPreview dragPreview = InventoryDesktopScreen\.this\.dragSlotPreview\(slot\)(?:(?!\r?\n        @Override).)*if \(dragPreview != null\)(?:(?!\r?\n        @Override).)*renderItemStack\(' -Label 'Sophisticated textureless slots render live drag previews before acknowledgement'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)PendingPickupAll delayedPickupAll = this\.pendingPickupAll;.{0,1000}this\.pendingPickupAll = delayedPickupAll;\s*this\.dispatchPendingPickupAll\("carried-sync"\);' -Label '26.2 double-click collection waits for the first click carried synchronization'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private List<Integer> visiblePickupAllSessions\((?:(?!\r?\n    private).)*sourceSessions\.add\(window\.session\.sessionId\(\)\)(?:(?!\r?\n    private).)*sourceSessions\.add\(DesktopPackets\.PLAYER_MENU_SESSION\)' -Label '26.2 pickup-all includes visible detached containers and the player inventory'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private boolean handleBundleScroll\(.{0,700}DesktopItemSourceLocks\.isSlotLocked.{0,500}return true;.{0,300}BundleItem\.getNumberOfItemsToShow' -Label '26.2 locked Backpack bundles consume wheel input without changing selection'
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)public static boolean selectBundleItem\(.{0,900}!canDispatchOptimisticMutationNow\(\).{0,500}boolean queued = queueMutation\("bundle-select".{0,1000}return immediateMutationDispatched\("bundle-select", queued\);' -Label '26.2 bundle selection reports only an immediately dispatched optimistic mutation'
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)public static boolean canAcceptMutationIntent\(\).{0,300}!mutationQueueBlocked.{0,300}MUTATION_QUEUE\.size\(\) < MAX_QUEUED_MUTATIONS' -Label '26.2 optimistic menu actions share the bounded mutation-intent admission gate'
Assert-JavaMethodMatches -Path $desktopInventoryScreen -SignaturePattern 'private void selectBundleItem\([^)]*\)' -Pattern '(?s)sent = DesktopContainerClient\.queueBundleDeselect\([^;]*;\s*if \(sent\) return;\s*\} else \{\s*sent = DesktopContainerClient\.selectBundleItem\([^;]*;\s*\}\s*if \(!sent\) \{[^}]*\} else \{\s*var adapter = [^;]*;\s*if \(adapter == null\) net\.minecraft\.world\.item\.BundleItem\.toggleSelectedItem\(stack, selectedItemIndex\);\s*else adapter\.select\(' -Label '26.2 optimistic bundle and adapter selection occur only after mutation acceptance'
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)acceptMutationAck\(DesktopMutationAckPayload payload\).{0,500}CAP_MULTI_MENU_GESTURES.{0,300}payload\.playerSessionToken\(\) != playerSessionToken.{0,1200}payload\.mutationId\(\) != inFlight\.mutationId\(\).{0,900}dispatchNextMutation\(\)' -Label '26.2 client validates mutation acknowledgement nonce, token, id, and ordering'
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)MUTATION_TIMEOUT_NANOS.{0,40000}markTimedOut\(\);.{0,200}discardPendingMutations\("ack-timeout"\);.{0,200}mutationQueueBlocked = true' -Label '26.2 mutation timeout fails closed while allowing a late acknowledgement to recover'
Assert-Count -Path $desktopContainerSessions -Text 'context.player(), payload.connectionNonce(), payload.playerSessionToken(), payload.mutationId()' -Expected ($serializedMutationPayloads.Count - 1) -Label '26.2 wraps direct item, menu, crafting, and cooking receivers in the serialized server lane'
Assert-Matches -Path $desktopPackets -Pattern 'record DesktopCraftStackToWindowPayload\(DesktopCraftToWindowPayload request\)' -Label '26.2 stack crafting reuses the authenticated single-craft request'
Assert-Contains -Path $desktopContainerSessions -Text 'context.player(), payload.request().connectionNonce(), payload.request().playerSessionToken(), payload.request().mutationId(), "craft-stack-to-window"' -Label '26.2 stack crafting retains request authentication in the serialized server lane'
Assert-JavaMethodMatches -Path $desktopContainerSessions -SignaturePattern 'private static void handleRecipeHoverMutation\(ServerPlayer player, DesktopPackets\.DesktopRecipeHoverPayload payload\)' -Pattern 'handleMutation\(player, payload\.connectionNonce\(\), payload\.playerSessionToken\(\), payload\.mutationId\(\),' -Label '26.2 recipe hover authenticates and orders mutations through the serialized server lane'
Assert-JavaMethodMatches -Path $desktopContainerSessions -SignaturePattern 'private static void handleMutation\(\s*ServerPlayer player, long connectionNonce, long playerSessionToken, long mutationId, String operation,\s*double preAuthorizationCost, Runnable mutation, Runnable beforeAcknowledgement\s*\)' -Pattern '(?s)authorizesMutationConnection\(connectionNonce, playerSessionToken\).*acceptMutation\(mutationId\).*finally\s*\{\s*try\s*\{\s*beforeAcknowledgement\.run\(\);\s*\}\s*finally\s*\{\s*if \(acknowledge\) finishMutation\(player, sessions, mutationId, sequenceAccepted\);' -Label '26.2 server authenticates and orders mutations before cleanup and acknowledgement'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void finishMutation\(.{0,700}new DesktopMutationAckPayload\(.{0,300}sequenceAccepted' -Label '26.2 server acknowledges every authenticated sequence after handler-owned synchronization'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)sequence rejected player=.{0,700}allowResync\(player, operation \+ "-sequence"\).{0,200}resyncGesture\(player, sessions\)' -Label '26.2 rejected sequences use the strict resync limiter before a full-session snapshot'
Assert-NotMatches -Path $desktopContainerSessions -Pattern '(?s)private static void finishMutation\(.{0,500}broadcastGesture\(' -Label '26.2 mutation acknowledgements do not add an unconditional full-session broadcast'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void selectBundleItem\(.{0,1800}runGestureMutation\(.{0,700}slot\.setChanged\(\);' -Label '26.2 successful bundle selection persists its selected item before releasing its mutation lane'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void selectBundleItem\((?:(?!\r?\n    private static).)*broadcastGesture\(' -Label '26.2 bundle selection broadcasts its authoritative visual state before acknowledgement'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)replacement\.playerSessionToken = nextToken\(\);.{0,250}replacement\.lastMutationId = 0L;.{0,500}new DesktopPlayerSessionPayload' -Label '26.2 player-token rotation starts a matching mutation sequence epoch'
Assert-Contains -Path $desktopMenuSlots -Text 'default boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot)' -Label '26.2 menu adapters can reserve special slots for native quick moves'
Assert-Matches -Path $sophisticatedCoreCompat -Pattern '(?s)allowsTargetedQuickMoveSource\(.{0,500}slot instanceof StorageUpgradeSlot.{0,200}getSlotUpgradeContainer\(slot\)\.isEmpty\(\)' -Label 'Sophisticated upgrade and upgrade-panel slots cannot use cross-menu quick-move routing'
Assert-Matches -Path $sophisticatedCoreCompat -Pattern '(?s)SETTINGS_MENU_GESTURE_POLICY.{0,1800}allowsTargetedQuickMoveSource\(.{0,200}return false;' -Label 'Sophisticated settings slots cannot use cross-menu quick-move routing'
Assert-Matches -Path $sophisticatedCoreCompat -Pattern '(?s)SETTINGS_MENU_GESTURE_POLICY.{0,1600}allowsPickupAllAnchor\(.{0,250}return false;' -Label 'Sophisticated settings slots cannot anchor desktop-wide pickup-all'
Assert-Count -Path $desktopContainerSessions -Text 'allowsQuickMoveRouting(' -Expected 5 -Label '26.2 server enforces special-source routing for single, batch, and crafting quick moves'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void quickMove\(.{0,5000}!allowsQuickMoveRouting\(source\.menu, source\.slot, payload\.targetKind\(\)\).{0,500}resyncGesture\(player, sessions\);' -Label '26.2 server rejects disallowed targets for special quick-move sources'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void quickMoveAll\(.{0,5000}for \(AuthorizedSlot source : sources\).{0,1800}!allowsQuickMoveRouting\(source\.authorization\(\)\.menu\(\), slot, payload\.targetKind\(\)\).{0,500}resyncGesture\(player, sessions\);' -Label '26.2 server validates every special source before a batch quick move'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static boolean allowsQuickMoveRouting\(.{0,500}DesktopMenuBindings\.allowsTargetedQuickMoveSource\(menu, slot\).{0,300}targetKind == DesktopPackets\.QUICK_TARGET_DEFAULT.{0,200}DesktopMenuBindings\.useNativeQuickMove\(menu\)' -Label '26.2 default-only native quick moves cannot bypass special-source policy'

Assert-Count -Path $desktopContainerSessions -Text 'proportionalBatchCost(payload.' -Expected 4 -Label '26.2 variable-size gesture packets are precharged proportionally'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void handleMutation\(.{0,1800}sequence == MutationSequence\.NEXT.{0,300}preAuthorizationCost.{0,300}allowOperation\(.{0,300}mutation\.run\(\)' -Label '26.2 proportional gesture cost is charged only after mutation ordering and before payload authorization'
Assert-NotMatches -Path $desktopContainerSessions -Pattern '(?s)private static void dragSlots\((?:(?!\r?\n    private static).)*allowOperation\(player, "drag-slots", 1\.0D\)' -Label '26.2 drag does not double-charge after its proportional precharge'
Assert-NotMatches -Path $desktopContainerSessions -Pattern '(?s)private static void quickMoveAll\((?:(?!\r?\n    private static).)*allowOperation\(player, "quick-move-all", 1\.0D\)' -Label '26.2 quick-move-all does not double-charge after its proportional precharge'
Assert-NotMatches -Path $desktopContainerSessions -Pattern '(?s)private static void pickupAll\((?:(?!\r?\n    private static).)*allowOperation\(player, "pickup-all", 1\.0D\)' -Label '26.2 pickup-all does not double-charge after its encoded-session precharge'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void pickupAll\(.{0,2500}MAX_PICKUP_ALL_LOGICAL_SLOTS - totalLogicalSlots.{0,900}pickup-all-logical-scan.{0,200}Math\.min\(64\.0D, supplementalScanCost\)' -Label '26.2 pickup-all bounds and proportionally charges its authorized logical-slot scan'

Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void dragSlots\((?:(?!\r?\n    private static).)*new SlotMutationPlan\((?:(?!\r?\n    private static).)*verifyDragPhysicalTargets\(plans\)(?:(?!\r?\n    private static).)*setByPlayer\(plan\.expected\(\), plan\.before\(\)\)(?:(?!\r?\n    private static).)*setSharedCarried\(player, sessions, carriedAfter\)(?:(?!\r?\n    private static).)*rollbackDrag\(' -Label '26.2 mixed drag snapshots and verifies every physical target before committing its cursor'
$recovery = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\server\SlotRollback.java'
$slotPlan = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\server\SlotMutationPlan.java'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static SlotRollback rollback\(.{0,240}setSharedCarried\(player, sessions, stack\).{0,200}restoreSlot\(player, sessions, menu, slot, snapshot, description\)' -Label 'native rollback uses shared cursor publication and network-scoped writes'
Assert-Matches -Path $slotPlan -Pattern '(?s)boolean stillBound\(\).{0,140}matchesPhysicalSlot\(.{0,180}boolean claim\(.{0,140}stillBound\(\) && rememberPhysicalSlot\(' -Label 'restore claims require current and unique physical identity'
Assert-Matches -Path $recovery -Pattern '(?s)private boolean restoreTargets\(.{0,300}for \(int index = plans\.size\(\) - 1; index >= 0; index--\).{0,200}plan\.claim\(restored\).{0,650}restorer\.restore\(' -Label 'failed gestures restore unique targets in reverse callback order'
Assert-Matches -Path $recovery -Pattern '(?s)void rollbackDrag\(.{0,250}restoreTargets\(.{0,120}restoreGestureCursor\(plans, carriedBefore, false, clone, bound\)' -Label 'failed drag restores targets before accounting for unreverted credit'
Assert-Matches -Path $recovery -Pattern '(?s)private void restoreGestureCursor\(.{0,500}measure\(.{0,200}restoreCursor\(.{0,150}measure\(.{0,350}cursorMenu\.setCarried\(' -Label 'failed gestures reconcile cursor credit after callbacks including publication'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void pickupAll\((?:(?!\r?\n    private static).)*new SlotMutationPlan\((?:(?!\r?\n    private static).)*safeTake\((?:(?!\r?\n    private static).)*verifyPickupSources\(plans\)(?:(?!\r?\n    private static).)*rollbackPickupAll\(' -Label '26.2 pickup-all snapshots and verifies every physical source transactionally'
Assert-Matches -Path $recovery -Pattern '(?s)void rollbackPickupAll\(.{0,180}restoreTargets\(.{0,100}restoreGestureCursor\(plans, carriedBefore, true, false, bound\)' -Label 'pickup-all restores before crediting verified losses'
Assert-Matches -Path $recovery -Pattern '(?s)private Balance measure\(.{0,600}plan\.stillBound\(\).{0,240}rememberPhysicalSlot\(.{0,950}observedSourceLoss\(.{0,200}observedTargetGain\(' -Label 'rollback measures each physical slot once and tracks both losses and gains'
$budgetedMoves = @('quickMove', 'quickMoveAll', 'executeSortTransfers', 'storageAction', 'craftToWindow')
Assert-Count -Path $desktopContainerSessions -Text 'new QuickMoveWorkBudget(MAX_QUICK_MOVE_TRANSACTION_WORK)' -Expected $budgetedMoves.Count -Label '26.2 single, batch, sort, storage and crafting moves allocate hard work budgets'
foreach ($move in $budgetedMoves) {
    $arguments = if ($move -eq 'craftToWindow') { '[^)]*boolean stack' } else { '[^)]*' }
    Assert-JavaMethodMatches -Path $desktopContainerSessions -SignaturePattern "private static void $move\($arguments\)" -Pattern 'new QuickMoveWorkBudget\(MAX_QUICK_MOVE_TRANSACTION_WORK\)' -Label "26.2 $move has its own transaction budget"
}
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void quickMoveAll\((?:(?!\r?\n    private static).)*QuickMoveWorkBudget quickMoveWork = new QuickMoveWorkBudget\(MAX_QUICK_MOVE_TRANSACTION_WORK\)(?:(?!\r?\n    private static).)*for \(QuickMoveSourceSnapshot source : sourceSnapshots\)(?:(?!\r?\n    private static).)*moveSlotStack\((?:(?!\r?\n    private static).)*quickMoveWork' -Label '26.2 batch quick move shares one bounded validation budget across every source'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static boolean moveSlotStack\((?:(?!\r?\n    private static).)*workBudget\.consume\((?:(?!\r?\n    private static).)*try \{(?:(?!\r?\n    private static).)*insertIntoMatchingSlots\(' -Label '26.2 quick move reserves worst-case validation work before slot callbacks'
Assert-JavaMethodMatches -Path $desktopContainerSessions -SignaturePattern 'private static int insertQuickMoveTarget\([^)]*int offered\s*\)' -Pattern '(?s)ItemStack attempt = sourceBefore\.copyWithCount\(offered\);.*?returnedRemainder\[0\] = target\.safeInsert\(attempt\).*?ItemStack remainder = returnedRemainder\[0\];.*?remainder\.getCount\(\) > offered' -Label '26.2 generic quick moves use the target callback returned remainder and enforce the offered count'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static int insertQuickMoveTarget\(.{0,3200}ItemStack\.matches\(expectedTarget, target\.getItem\(\)\).{0,700}ItemStack\.matches\(sourceBefore, source\.slot\.getItem\(\)\)' -Label '26.2 generic quick moves verify their exact target gain and unchanged source'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static int insertQuickMoveTarget\(.{0,4200}setByPlayer\(sourceAfter\.copy\(\), sourceBefore\.copy\(\)\).{0,800}moving\.setCount\(sourceAfter\.getCount\(\)\)' -Label '26.2 generic quick moves advance their shared remainder only after verified source consumption'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)rollback\(player, sessions\)\.rollbackQuickMoveTransaction\(.{0,200}source\.physicalOwner, source\.physicalIndex, sourceBefore' -Label 'quick move retains the original physical source binding for recovery'
Assert-Matches -Path $recovery -Pattern '(?s)void rollbackQuickMoveTransaction\(.{0,250}restoreTargets\(.{0,180}restoreSource\(source, before, bound, measure\(.{0,270}restoreCursor\(.{0,200}restoreSource\(.{0,200}measure\(' -Label 'quick moves reconcile callback effects before and after source restoration'
Assert-Matches -Path $recovery -Pattern '(?s)private void restoreSource\(.{0,250}source\.stillBound\(\).{0,450}remaining\(before, bound, credit\).{0,100}expected = ItemStack\.EMPTY.{0,200}restorer\.restore\(source\.menu\(\), source\.slot\(\), expected' -Label 'failed quick moves never replenish a source behind unverified or rebound target credit'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void clickMenu\((?:(?!\r?\n    private static).)*catch \(RuntimeException exception\).{0,200}throw exception;' -Label '26.2 click callback failures escape to full mutation recovery'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void button\((?:(?!\r?\n    private static).)*catch \(RuntimeException exception\).{0,200}throw exception;' -Label '26.2 button callback failures escape to full mutation recovery'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void placeRecipe\((?:(?!\r?\n    private static).)*catch \(RuntimeException exception\).{0,200}throw exception;' -Label '26.2 recipe callback failures escape to full mutation recovery'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void transferJeiRecipe\((?:(?!\r?\n    private static).)*target\.menu\(\) instanceof AbstractCraftingMenu.{0,2600}catch \(RuntimeException exception\).{0,200}throw exception;' -Label '26.2 JEI crafting callback failures escape to full mutation recovery'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void customPayload\((?:(?!\r?\n    private static).)*catch \(RuntimeException exception\).{0,200}throw exception;' -Label '26.2 custom callback failures escape to full mutation recovery'

Assert-Matches -Path $desktopItemSourceLocks -Pattern '(?s)type = menuType\(menu\);.{0,150}resolver = RESOLVERS\.get\(type\);\s*external = EXTERNAL\.get\(type\);.{0,200}if \(resolver == null && external == null\)\s*return NOOP_LEASE;' -Label 'explicit leases remain optional when no inventory or external resolver is registered'
Assert-Contains -Path $desktopItemSourceLocks -Text 'AutomaticContainerSources.locksInRange(' -Label 'inferred native hosts participate in slot and range checks'
Assert-Contains -Path $desktopItemSourceLocks -Text 'AutomaticContainerSources.anyLockedSourceMatches(player, predicate)' -Label 'inferred native hosts participate in recipe matching'
Assert-JavaMethodMatches -Path $desktopItemSourceLocks -SignaturePattern 'static Lease acquireSources\([^)]*\)' -Pattern '(?s)int slot = source\.inventorySlot\(\);.*?keys\[i\] = new SourceKey\(slot, source\.identity\(\)\);.*?updated\.put\(keys\[i\], new ActiveLock\(sources\.get\(i\)\.identityMatcher\(\)\)\);.*?active\.references\+\+;.*?return new ActiveLease\(inventory, keys\);' -Label 'item-source locks are identity-keyed and reference counted across sessions'
Assert-JavaMethodMatches -Path $desktopItemSourceLocks -SignaturePattern 'private static boolean isCurrentSource\(Player player, SourceKey key, ActiveLock active\)' -Pattern 'return !current\.isEmpty\(\) && active\.matches\(current\);' -Label 'item-source validity uses its stable matcher'
Assert-JavaMethodMatches -Path $desktopItemSourceLocks -SignaturePattern 'private static void release\(Inventory inventory, SourceKey\[\] keys\)' -Pattern '(?s)for \(var key : keys\).*?if \(active != null && --active\.references == 0\) \{[^}]*updated\.remove\(key\);.*?if \(updated\.isEmpty\(\)\) ACTIVE\.remove\(inventory\);\s*else ACTIVE\.put\(inventory, Map\.copyOf\(updated\)\);' -Label 'each item-source entry releases only after its last lease'
Assert-Matches -Path $desktopItemSourceLocks -Pattern '(?s)hasLockedSourceInRange\((?:(?!\r?\n    public static).)*inventorySlot >= fromInclusive(?:(?!\r?\n    public static).)*inventorySlot < toExclusive(?:(?!\r?\n    public static).)*isCurrentSource\(' -Label 'item-source range checks accept only current identity-matched locks'
Assert-JavaMethodMatches -Path (Join-Path $sharedBackpacks 'BackpackInventorySlots.java') -SignaturePattern 'static int physical\(String handler, int slot\)' -Pattern '(?s)switch \(handler\).*?MAIN_INVENTORY -> slot >= 0 && slot < Inventory\.INVENTORY_SIZE \? slot : -1;.*?OFFHAND_INVENTORY -> slot == 0 \? Inventory\.SLOT_OFFHAND : -1;.*?ARMOR_INVENTORY ->\s*slot == 0 \|\| slot == chestSlot\(\) - Inventory\.INVENTORY_SIZE \? chestSlot\(\) : -1;\s*default -> -1;' -Label 'Sophisticated resolver maps main, offhand and worn slots and rejects unknown handlers'
Assert-JavaMethodMatches -Path $sophisticatedBackpackItemLocks -SignaturePattern 'private static DesktopItemSources\.Source resolve\([^)]*\)' -Pattern '(?s)ContextType\.ITEM_BACKPACK.*?saltsInventoryUpdate\$getHandlerName\(\).*?int inventorySlot = BackpackInventorySlots\.physical\(handlerName, handlerSlot\);.*?getPlayerInventoryHandler\(handlerName\).*?getStackInSlot\(player, itemContext\.saltsInventoryUpdate\$getIdentifier\(\), handlerSlot\).*?getContentsUuid\(\).*?new DesktopItemSources\.Source\(\s*inventorySlot,.*?matchesContentsUuid\(stack, contentsUuid\)' -Label 'Sophisticated source resolver locks the exact top-level held or worn item Backpack'
Assert-Matches -Path $sophisticatedBackpackItemLocks -Pattern '(?s)matchesContentsUuid\(ItemStack stack, UUID contentsUuid\).{0,300}BackpackWrapper\.fromStack\(stack\)\.getContentsUuid\(\)\.filter\(contentsUuid::equals\)' -Label 'Sophisticated source identity survives mutable Backpack component updates via contents UUID'
Assert-Contains -Path $sophisticatedBackpacksCompat -Text 'SophisticatedBackpackItemLocks.register(backpack, settings);' -Label '26.2 NeoForge registers item Backpack locks for main and settings menus'
Assert-Matches -Path $sophisticatedCoreCompat -Pattern '(?s)TransferItemsPayload\.TYPE\.id\(\)(?:(?!\r?\n        register).)*!payload\.transferToInventory\(\)(?:(?!\r?\n        register).)*DesktopItemSources\.hasLockedSourceInRange\(context\.player\(\), 9, Inventory\.INVENTORY_SIZE\)(?:(?!\r?\n        register).)*context\.broadcastChanges\(\);\s*return;' -Label 'Sophisticated bulk transfer-to-storage cannot move an open item Backpack into itself'
Assert-Matches -Path $sophisticatedCoreCompat -Pattern '(?s)TransferFullSlotPayload\.TYPE\.id\(\).{0,300}runForValidUnlockedSlot\(context, payload\.slotId\(\)' -Label 'Sophisticated full-slot transfers use the locked-source-aware handler'
Assert-Matches -Path $sophisticatedCoreCompat -Pattern '(?s)private static void runForValidUnlockedSlot\((?:(?!\r?\n    private static).)*DesktopItemSources\.isSlotLocked\(context\.player\(\), DesktopMenuBindings\.slot\(context\.menu\(\), slotId\)\)' -Label 'Sophisticated full-slot transfer rejects the exact locked Backpack source'
Assert-Matches -Path $sophisticatedMixinPlugin -Pattern '(?s)mixinClassName\.endsWith\("\.BackpackContextItemAccessor"\).{0,200}mixinClassName\.endsWith\("\.ServerGamePacketListenerItemLockMixin"\).{0,200}return this\.backpacksEnabled;' -Label 'item-lock mixins remain guarded by Sophisticated Backpacks presence'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)hasOpenSessionMatching\(Player player, Predicate<AbstractContainerMenu> menuPredicate\).{0,800}menuPredicate\.test\(session\.menu\)' -Label 'detached menu ownership can be checked without exposing session state'
Assert-Matches -Path $sophisticatedStorageOpenersMixin -Pattern '(?s)counter instanceof SophisticatedOpenersCounter.{0,500}hasOpenSessionMatching.{0,900}player\.containerMenu = desktopMenu;.{0,500}counter\.isOwnContainer\(player\).{0,300}finally \{\s*player\.containerMenu = previousMenu;' -Label 'Sophisticated physical storage opener checks use official ownership semantics for detached menus'
Assert-Matches -Path $sophisticatedMixinPlugin -Pattern 'if \(mixinClassName\.endsWith\("\.SophisticatedStorageOpenersMixin"\)(?:\s*\|\| mixinClassName\.endsWith\("\.\w+Mixin"\))*\) \{\s*return this\.storageEnabled;\s*\}' -Label 'storage opener mixin remains guarded by Sophisticated Storage presence'
Assert-Contains -Path $desktopContainerSession -Text 'this.sourceLock = DesktopItemSourceLocks.acquire(player, menu);' -Label 'client detached sessions acquire their registered item-source lease'
Assert-JavaMethodMatches -Path $desktopContainerSession -SignaturePattern '(?m)^    public void close\(\)' -Pattern '(?s)if \(this\.closed\) \{\s*return;\s*\}\s*this\.closed = true;.*this\.sourceLock\.close\(\)' -Label 'client detached sessions release their item-source lease exactly once'
Assert-Matches -Path $desktopContainerClient -Pattern '(?s)DesktopContainerSession session = null;\s*boolean sessionHandedOff = false;(?:(?!ClientPlayNetworking\.registerGlobalReceiver).)*openOrAddSession\(context\.client\(\), session, payload\.display\(\)\.visible\(\)\);\s*sessionHandedOff = true;(?:(?!ClientPlayNetworking\.registerGlobalReceiver).)*catch \(RuntimeException exception\) \{\s*if \(!sessionHandedOff && session != null\) \{\s*session\.close\(\);' -Label 'failed client reconstruction releases its provisional item-source lease'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)this\.sessions\.remove\(transitionReplacedSession\);\s*transitionReplacedSession\.close\(\)' -Label 'client atomic session transitions release the replaced item-source lease'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private void clearForOwnerChange\(String reason\).{0,1200}for \(DesktopContainerSession session : this\.sessions\) \{\s*session\.close\(\);\s*\}\s*this\.sessions\.clear\(\)' -Label 'client disconnect and owner teardown release every item-source lease'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)canDragDistributeTo\(SlotHit hit\).{0,500}DesktopItemSourceLocks\.isSlotLocked' -Label 'client drag distribution rejects the locked Backpack source'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private void slotClicked\(SlotHit hit, int button, ContainerInput input\).{0,500}DesktopItemSources\.shouldRejectClick' -Label 'client Salt clicks reject the locked Backpack source'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private void quickMoveSlot\(SlotHit hit\).{0,500}DesktopItemSourceLocks\.isSlotLocked' -Label 'client quick moves reject the locked Backpack source'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)private void handleWorldClick\(MouseButtonEvent event\).{0,500}DesktopItemSources\.isSelectedSlotLocked.{0,1200}private void handleGameplayClick\(MouseButtonEvent event\).{0,500}DesktopItemSources\.isSelectedSlotLocked' -Label 'client cursor and crosshair world input cannot use the selected locked Backpack source'
Assert-Matches -Path $desktopInventoryScreen -Pattern '(?s)handleSlotKeyPressed\(SlotHit hit, KeyEvent event\).{0,600}boolean lockedHit = .{0,200}DesktopItemSourceLocks\.isSlotLocked.{0,1600}DesktopItemSources\.isSelectedSlotLocked.{0,1600}DesktopItemSourceLocks\.isInventorySlotLocked' -Label 'client drop, swap, pick, and hotbar keys cannot mutate the locked Backpack source'
Assert-JavaMethodMatches -Path $desktopContainerSessions -SignaturePattern 'private void initialize\(ServerPlayer player, Session session\)' -Pattern '(?s)session\.sourceLock = DesktopItemSourceLocks\.acquire\(player, session\.menu\);\s*this\.sessions\.put\(session\.sessionId, session\);\s*registered = true;.*?if \(!registered\).*?finally \{\s*session\.releaseSourceLock\(\);' -Label 'server acquires source locks before registration and releases on registration failure'
Assert-JavaMethodMatches -Path $desktopContainerSessions -SignaturePattern 'private void close\(ServerPlayer player, int sessionId, boolean notifyClient, boolean individualClose\)' -Pattern 'if \(cleared\) cleanup\.removeMenu\(session\.menu, player\);\s*\} finally \{\s*cleanup\.attempt\(session::releaseSourceLock\);' -Label 'server detached sessions hold item-source leases through close and transition cleanup'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void quickMove\(.{0,4500}DesktopItemSourceLocks\.isSlotLocked\(player, source\.slot\)' -Label 'authenticated Salt quick moves reject locked Backpack sources'
Assert-Matches -Path $desktopContainerSessions -Pattern '(?s)private static void quickMove\(.{0,11000}targets\.removeIf\(slot -> DesktopItemSourceLocks\.isSlotLocked\(player, slot\)\)' -Label 'authenticated Salt quick moves reject locked Backpack destinations'
Assert-Contains -Path $desktopContainerSessions -Text 'DesktopItemSources.shouldRejectClick(player, menu, slotIndex, button, input, effectiveCarried)' -Label 'authenticated Salt clicks reject the locked Backpack source'
Assert-Count -Path $desktopContainerSessions -Text 'DesktopItemSourceLocks.anyLockedSourceMatches(' -Expected 2 -Label 'vanilla and JEI recipe transfers both exclude the locked Backpack source'
Assert-Matches -Path $sophisticatedServerItemLockMixin -Pattern '(?s)@Inject\(method = "handleContainerClick".{0,900}DesktopItemSources\.shouldRejectClick.{0,800}@Inject\(method = "handlePlayerAction".{0,1000}@Inject\(method = "handleUseItem".{0,700}@Inject\(method = "handleUseItemOn".{0,700}@Inject\(method = "handleInteract".{0,700}@Inject\(method = "handleSetCreativeModeSlot".{0,1200}@Inject\(method = "tryPickItem"' -Label 'NeoForge server rejects vanilla click, drop, swap, use, creative, and pick packets for the locked Backpack source'
Assert-Contains -Path $sophisticatedBackpackContextAccessor -Text '@Accessor("handlerName")' -Label 'Sophisticated item context exposes its top-level handler identity'

$fabricSourceLockRegistrations = @(Get-ChildItem -LiteralPath (Join-Path $sophisticatedFabricRoot 'src\main\java') -Recurse -Filter '*.java' -File |
    Where-Object { $_.FullName -notmatch '[\\/]api[\\/]' -and (Get-Content -LiteralPath $_.FullName -Raw).Contains('DesktopItemSourceLocks.register(') })
if ($fabricSourceLockRegistrations.Count -ne 0) {
    Add-Failure "26.2 Fabric unexpectedly registers item-source locking in: $($fabricSourceLockRegistrations.FullName -join ', ')"
} else {
    Write-Host 'PASS 26.2 Fabric registers no item-source locking behavior' -ForegroundColor Green
}

# Registration parity for 26.2 is covered by the shared target loop above.

foreach ($version in $versions) {
    if ($version -eq '26.3') {
        $fabricMetadata = Join-Path $RepoRoot 'versions\26.3\fabric\src\main\resources\fabric.mod.json'
        Assert-NotContains -Path $fabricMetadata -Text 'rei_client' -Label '26.3 omits REI until a compatible release exists'
        continue
    }
    $runtimeRei = Join-Path $RepoRoot "compatibility\versions\$version\fabric\src\main\java\com\salts_inventory_update\compat\rei\RuntimeReiRecipeBrowserAccess.java"
    Assert-File -Path $runtimeRei -Label "$version shared REI runtime access retained" | Out-Null

    $nonFabricLoader = if ($version -eq '1.20.1') { 'forge' } else { 'neoforge' }
    $nonFabricRei = Join-Path $RepoRoot "compatibility\versions\$version\$nonFabricLoader\src\main\java\com\salts_inventory_update\compat\rei\SaltsReiForgeClientPlugin.java"
    Assert-File -Path $nonFabricRei -Label "$version non-Fabric REI client plugin retained" | Out-Null
}

$versionDifferences = Join-Path $RepoRoot 'version_differences.md'
$emiRuntime = Join-Path $RepoRoot 'compatibility\versions\1.21.1\fabric\src\main\java\com\salts_inventory_update\compat\emi\RuntimeEmiRecipeBrowserAccess.java'
$emiBootstrap = Join-Path $RepoRoot 'compatibility\versions\1.21.1\fabric\src\main\java\com\salts_inventory_update\compat\emi\EmiRecipeBrowserBootstrap.java'
$emiFabricPlugin = Join-Path $RepoRoot 'compatibility\versions\1.21.1\fabric\src\main\java\com\salts_inventory_update\compat\emi\SaltsEmiClientPlugin.java'
$emiNeoForgePlugin = Join-Path $RepoRoot 'compatibility\versions\1.21.1\neoforge\src\main\java\com\salts_inventory_update\compat\emi\SaltsEmiForgeClientPlugin.java'
$emiFabricMetadata = Join-Path $RepoRoot 'compatibility\versions\1.21.1\fabric\src\main\resources\fabric.mod.json'
$emiClientStartup = Join-Path $RepoRoot 'compatibility\versions\1.21.1\fabric\src\main\java\com\salts_inventory_update\compat\CompatibilityBootstrap.java'
Assert-Contains -Path $versionDifferences -Text 'Minecraft 1.21.1 and earlier versions support EMI integration.' -Label 'EMI version boundary is documented'
Assert-Contains -Path $versionDifferences -Text 'the 26.3 NeoForge build will add this integration when Sophisticated publishes for 26.3' -Label 'Sophisticated loader/version boundary is documented'
Assert-Contains -Path $versionDifferences -Text 'single Salt frame' -Label 'Sophisticated single-frame composition is documented'
Assert-Contains -Path $versionDifferences -Text 'Every Fabric target continues to use the complete native Sophisticated screens' -Label 'Fabric Sophisticated behavior is documented as unchanged'
Assert-Contains -Path $versionDifferences -Text 'Decoration Table is intentionally excluded' -Label 'Sophisticated Decoration Table exclusion is documented'
Assert-Contains -Path $versionDifferences -Text 'compact Sophisticated toolbar sits at the left above the raised storage grid' -Label 'Sophisticated compact raised header is documented'
Assert-Contains -Path $versionDifferences -Text 'temporarily hides the sort and transfer controls' -Label 'Sophisticated search-aware toolbar behavior is documented'
Assert-Contains -Path $versionDifferences -Text 'initial size that exposes every storage row that fits' -Label 'Sophisticated all-row preferred default is documented'
Assert-Contains -Path $versionDifferences -Text 'scrollbar gutter only while scrolling is actually required' -Label 'Sophisticated conditional scrollbar reserve is documented'
Assert-Contains -Path $versionDifferences -Text 'snaps the frame back to the useful storage-row count' -Label 'Sophisticated useful-height resize snap is documented'
Assert-Contains -Path $versionDifferences -Text 'spaced, Salt-framed rail attached to the left side' -Label 'Sophisticated attached upgrade rail is documented'
Assert-Contains -Path $versionDifferences -Text 'exact hosted slot grid instead of retaining Sophisticated''s native outer margins' -Label 'Sophisticated compact width without duplicated native margins is documented'
Assert-Contains -Path $versionDifferences -Text 'save, load, and export controls instead occupy the same tucked-under Salt-framed left tab design' -Label 'Sophisticated settings template rail is documented'
Assert-Contains -Path $versionDifferences -Text 'Every visible right-side native tab replaces its original tab plate with an individual Salt window frame' -Label 'Sophisticated individual right tab frames are documented'
Assert-Contains -Path $versionDifferences -Text 'base window grows only enough to meet the bottom of that closed tab stack' -Label 'Sophisticated closed right tab minimum height is documented'
Assert-Contains -Path $versionDifferences -Text 'Limited Barrels and their settings retain enough fixed body space' -Label 'Sophisticated limited settings specialized sizing is documented'
Assert-Contains -Path $versionDifferences -Text 'one canonical item origin' -Label 'Sophisticated main and popup slot alignment is documented'
Assert-Contains -Path $versionDifferences -Text 'same authenticated detached-container session as the main storage grid' -Label 'Sophisticated popup slot drag routing is documented'
Assert-Contains -Path $versionDifferences -Text 'that exact source Backpack is locked for the lifetime of its Salt session' -Label 'Sophisticated item Backpack source lock is documented'
Assert-Contains -Path $versionDifferences -Text 'exclusive to Forge and NeoForge and does not change Fabric behavior' -Label 'Sophisticated item-source lock loader boundary is documented'
Assert-Contains -Path $versionDifferences -Text 'physical Sophisticated Storage block remains visibly open' -Label 'Sophisticated detached storage opener lifetime is documented'
Assert-Contains -Path $emiRuntime -Text 'RecipeBrowserProviders.EMI' -Label '1.21.1 shared EMI runtime access retained'
Assert-Contains -Path $emiRuntime -Text 'EmiCraftingRecipe' -Label '1.21.1 EMI crafting transfer support retained'
foreach ($emiGame in '1.20.1', '1.21.1') {
    $browserBase = "versions/$emiGame/fabric/src/main/java/com/salts_inventory_update"
    $emiProvider = Join-Path $RepoRoot "compatibility/$browserBase/compat/emi/RuntimeEmiRecipeBrowserAccess.java"
    Assert-JavaMethodMatches -Path $emiProvider -SignaturePattern 'public boolean toggleFavorite\(RecipeBrowserEntry entry\)' -Pattern '(?s)EmiFavorites\.canFavorite\(.*?EmiFavorites\.removeFavorite\(.*?EmiFavorites\.addFavorite\(' -Label "$emiGame EMI adds and removes native favorites"
    Assert-Contains -Path $emiProvider -Text 'EmiFavorites.favorites' -Label "$emiGame EMI reads the native favorites collection"
    $browserDesktop = Join-Path $RepoRoot "$browserBase/client/InventoryDesktopScreen.java"
    Assert-JavaMethodMatches -Path $browserDesktop -SignaturePattern 'private List<JeiRecipeLayoutPlacement> visibleJeiRecipePlacements\([^)]*\)' -Pattern '(?s)int spacing = JEI_RECIPE_MIN_PADDING;\s*int y = this\.jeiRecipeLayoutAreaY\(window\) \+ spacing;.*?y \+= recipeHeight \+ spacing;' -Label "$emiGame EMI tag recipes stay top-packed even in tall windows"
}
Assert-Contains -Path $emiRuntime -Text 'cachedIndexEntriesByType' -Label '1.21.1 EMI index rendering cache retained'
Assert-Contains -Path $emiRuntime -Text 'recipeWidgetCache' -Label '1.21.1 EMI recipe widget cache retained'
Assert-Contains -Path $emiRuntime -Text 'EMI_INGREDIENT_RECIPE_MAX_HEIGHT' -Label '1.21.1 EMI tag recipes use compact paging'
Assert-Contains -Path $emiRuntime -Text 'renderHoveredSlot' -Label '1.21.1 EMI hover highlight renders beneath slot contents'
Assert-Contains -Path $emiRuntime -Text 'renderRecipeTooltip' -Label '1.21.1 EMI recipe widget tooltips retained'
Assert-Contains -Path $emiRuntime -Text 'JEMI_TAG_RECIPE_HEIGHT = 42' -Label '1.21.1 EMI compacts JEI tag recipes imported through JEMI'
Assert-Contains -Path $emiRuntime -Text 'compactJemiTagWidgets' -Label '1.21.1 EMI replaces oversized JEMI tag widget bounds'
Assert-Contains -Path $emiBootstrap -Text 'RecipeBrowserBridge.install(ACCESS)' -Label '1.21.1 EMI startup bootstrap retained'
foreach ($plugin in @($emiFabricPlugin, $emiNeoForgePlugin)) {
    Assert-Contains -Path $plugin -Text 'EmiRecipeBrowserBootstrap.reload()' -Label '1.21.1 EMI plugins refresh the active browser'
}
Assert-Contains -Path $emiRuntime -Text 'RecipeBrowserProviders.EMI;' -Label '1.21.1 EMI access declares the EMI source'
Assert-Contains -Path $emiClientStartup -Text 'com.salts_inventory_update.compat.emi.EmiRecipeBrowserBootstrap' -Label '1.21.1 client initializes EMI integration'
Assert-Contains -Path $emiFabricPlugin -Text 'implements EmiPlugin' -Label '1.21.1 Fabric EMI client plugin retained'
Assert-Contains -Path $emiNeoForgePlugin -Text '@EmiEntrypoint' -Label '1.21.1 NeoForge EMI client plugin retained'
Assert-Contains -Path $emiFabricMetadata -Text '"emi": [' -Label '1.21.1 Fabric EMI entrypoint metadata retained'
foreach ($version in @('1.21.11', '26.1.2', '26.2')) {
    $newerFabricMetadata = Join-Path $RepoRoot "versions\$version\fabric\src\main\resources\fabric.mod.json"
    Assert-NotContains -Path $newerFabricMetadata -Text '"emi": [' -Label "$version has no unsupported EMI entrypoint"
}

$packFormats = @{
    '1.20.1' = 15
    '1.21.1' = 34
    '1.21.11' = 75
    '26.1.2' = 84
    '26.2' = 88
    '26.3' = 97
}
$mixinLevels = @{
    '1.20.1' = 'JAVA_17'
    '1.21.1' = 'JAVA_21'
    '1.21.11' = 'JAVA_21'
    '26.1.2' = 'JAVA_25'
    '26.2' = 'JAVA_25'
    '26.3' = 'JAVA_25'
}
$canonicalHotbarDescription = 'Places the hotbar below the player inventory and creative windows and the offhand slot in the character window. The normal HUD hotbar and its indicators hide while Salt windows are open. Window Movement Control temporarily shows them and allows hotbar selection; otherwise wheel and hotbar keys cannot change the selected slot.'
foreach ($version in $versions) {
    $commonResources = Join-Path $RepoRoot "versions\$version\common\src\main\resources"
    Assert-Contains -Path (Join-Path $commonResources 'pack.mcmeta') -Text "`"pack_format`": $($packFormats[$version])" -Label "$version exact pack format"
    if ($version -in @('1.21.11', '26.1.2', '26.2', '26.3')) {
        Assert-Contains -Path (Join-Path $commonResources 'pack.mcmeta') -Text "`"min_format`": $($packFormats[$version])" -Label "$version exact minimum pack format"
        Assert-Contains -Path (Join-Path $commonResources 'pack.mcmeta') -Text "`"max_format`": $($packFormats[$version])" -Label "$version exact maximum pack format"
    }
    Assert-Contains -Path (Join-Path $commonResources 'salts_inventory_update.mixins.json') -Text "`"compatibilityLevel`": `"$($mixinLevels[$version])`"" -Label "$version Mixin/Java compatibility"
    Assert-Contains -Path (Join-Path $commonResources 'assets\salts_inventory_update\lang\en_us.json') -Text $canonicalHotbarDescription -Label "$version canonical hotbar translation"

    $resourceArtwork = Get-ChildItem -LiteralPath $commonResources -Recurse -Filter '*.pdn' -File -ErrorAction SilentlyContinue
    if ($resourceArtwork) {
        Add-Failure "$version resource tree contains editor artwork: $($resourceArtwork.FullName -join ', ')"
    } else {
        Write-Host "PASS $version resource tree excludes editor artwork" -ForegroundColor Green
    }

    $mixinRoot = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update\mixin"
    $mixinConfigPath = Join-Path $commonResources 'salts_inventory_update.mixins.json'
    if ((Assert-File -Path $mixinConfigPath -Label "$version mixin config") -and (Test-Path -LiteralPath $mixinRoot -PathType Container)) {
        $mixinConfig = Get-Content -LiteralPath $mixinConfigPath -Raw | ConvertFrom-Json
        $registeredMixins = @($mixinConfig.mixins) + @($mixinConfig.client) + @($mixinConfig.server)
        # Fabric-only native HUD hooks deliberately live outside the shared loader config.
        $fabricHudConfigPath = Join-Path $RepoRoot "versions\$version\fabric\src\main\resources\salts_inventory_update.fabric-hud.mixins.json"
        if (Assert-File -Path $fabricHudConfigPath -Label "$version Fabric HUD mixin config") {
            $fabricHudConfig = Get-Content -LiteralPath $fabricHudConfigPath -Raw | ConvertFrom-Json
            $registeredMixins += @($fabricHudConfig.client)
            Assert-Contains -Path (Join-Path $RepoRoot "versions\$version\fabric\src\main\resources\fabric.mod.json") -Text '${mod_id}.fabric-hud.mixins.json' -Label "$version Fabric metadata registers its separate HUD hooks"
        }
        # Match the shared Java roots selected for this target in build.gradle.kts.
        $mixinRoots = @($mixinRoot)
        $sharedSources = @('native-shared')
        if ($version -ne '1.20.1') { $sharedSources += 'modern-shared' }
        if ($version -notin @('1.20.1', '1.21.1')) { $sharedSources += 'identifier-shared' }
        foreach ($source in $sharedSources) {
            $sharedRoot = Join-Path $RepoRoot "versions\$source\src\main\java\com\salts_inventory_update\mixin"
            if (Test-Path -LiteralPath $sharedRoot -PathType Container) { $mixinRoots += $sharedRoot }
        }
        $declaredMixins = foreach ($root in $mixinRoots) {
            foreach ($file in Get-ChildItem -LiteralPath $root -Recurse -Filter '*.java' -File) {
                if ((Get-Content -LiteralPath $file.FullName -Raw).Contains('@Mixin')) {
                    Get-MixinClassName -Root $root -Source $file.FullName
                }
            }
        }
        $duplicateClasses = @($declaredMixins | Group-Object | Where-Object { $_.Count -gt 1 } | ForEach-Object { $_.Name })
        if ($duplicateClasses.Count -gt 0) {
            Add-Failure "$version duplicate mixin sources: $($duplicateClasses -join ', ')"
        }
        $missingMixins = @($declaredMixins | Where-Object { $_ -notin $registeredMixins })
        $staleMixins = @($registeredMixins | Where-Object { $_ -notin $declaredMixins })
        $duplicateMixins = @($registeredMixins | Group-Object | Where-Object { $_.Count -ne 1 } | ForEach-Object { $_.Name })
        if ($missingMixins.Count -gt 0) {
            Add-Failure "$version mixin classes are not registered: $($missingMixins -join ', ')"
        } elseif ($staleMixins.Count -gt 0) {
            Add-Failure "$version mixin config has missing classes: $($staleMixins -join ', ')"
        } elseif ($duplicateMixins.Count -gt 0) {
            Add-Failure "$version mixin classes are registered more than once: $($duplicateMixins -join ', ')"
        } else {
            Write-Host "PASS $version every mixin class is registered exactly once" -ForegroundColor Green
        }
    }
}

Assert-File -Path (Join-Path $RepoRoot 'artwork\window_controls.pdn') -Label 'canonical window-controls source artwork' | Out-Null
$nullableRoot = Join-Path $RepoRoot 'versions'
if (Get-Command rg -ErrorAction SilentlyContinue) {
    # Keep generated trees in this check, but avoid PowerShell materializing
    # every disposable world's directories as FileSystemInfo objects.
    $bundledNullable = @(& rg --files --hidden --no-ignore -g 'Nullable.java' -- $nullableRoot 2>$null |
        Where-Object { $_ -match 'org[\\/]jspecify[\\/]annotations' })
} else {
    $bundledNullable = @(Get-ChildItem -LiteralPath $nullableRoot -Recurse -Filter 'Nullable.java' -File -ErrorAction SilentlyContinue |
        Where-Object { $_.FullName -match 'org[\\/]jspecify[\\/]annotations' } | Select-Object -ExpandProperty FullName)
}
if ($bundledNullable) {
    Add-Failure "bundled JSpecify annotation sources remain: $($bundledNullable -join ', ')"
} else {
    Write-Host 'PASS no bundled JSpecify annotation sources' -ForegroundColor Green
}

$nonFabricRanges = @{
    '1.20.1' = @{ Loader = 'forge'; LanguageRange = '[47,48)'; ModRange = '[47.4.0,48)'; File = 'mods.toml' }
    '1.21.1' = @{ Loader = 'neoforge'; LanguageRange = '[4.0.34,5)'; ModRange = '[21.1.229,21.2)'; File = 'neoforge.mods.toml' }
    '1.21.11' = @{ Loader = 'neoforge'; LanguageRange = '[10,11)'; ModRange = '[21.11.42,21.12)'; File = 'neoforge.mods.toml' }
    '26.1.2' = @{ Loader = 'neoforge'; LanguageRange = '[11,12)'; ModRange = '[26.1.2.59-beta,26.1.3)'; File = 'neoforge.mods.toml' }
    '26.2' = @{ Loader = 'neoforge'; LanguageRange = '[11,12)'; ModRange = '[26.2.0.90,26.3)'; File = 'neoforge.mods.toml' }
    '26.3' = @{ Loader = 'neoforge'; LanguageRange = '[12,13)'; ModRange = '[26.3.0.22-beta,26.4)'; File = 'neoforge.mods.toml' }
}
foreach ($version in $versions) {
    $range = $nonFabricRanges[$version]
    $metadata = Join-Path $RepoRoot "versions\$version\$($range.Loader)\src\main\resources\META-INF\$($range.File)"
    Assert-Contains -Path $metadata -Text "loaderVersion = `"$($range.LanguageRange)`"" -Label "$version bounded javafml language-loader range"
    Assert-Contains -Path $metadata -Text "versionRange = `"$($range.ModRange)`"" -Label "$version bounded Forge/NeoForge mod range"
    Assert-Contains -Path $metadata -Text 'versionRange = "[${minecraft_version}]"' -Label "$version exact non-Fabric Minecraft range"
}

foreach ($entry in $loaderMatrix) {
    $version = $entry.Version
    $loader = $entry.Loader
    Write-Host "== $version $loader loader ==" -ForegroundColor Cyan

    $loaderSource = if ($loader -eq 'neoforge') { 'neoforge-shim' } else { "$version\$loader" }
    $loaderClass = Join-Path $RepoRoot "versions\$loaderSource\src\main\java\com\salts_inventory_update\$($entry.LoaderClass)"
    $metadata = Join-Path $RepoRoot "versions\$version\$loader\src\main\resources\$($entry.Metadata)"

    Assert-Contains -Path $loaderClass -Text 'DesktopPackets.registerPayloadTypes();' -Label "$version $loader payload registration"
    Assert-Contains -Path $loaderClass -Text 'DesktopContainerSessions.initialize();' -Label "$version $loader server session init"

    if ($entry.MetadataKind -eq 'fabric') {
        $clientClass = Join-Path $RepoRoot "versions\$version\$loader\src\main\java\com\salts_inventory_update\$($entry.ClientClass)"
        Assert-Contains -Path $clientClass -Text 'WindowedInventoryClient.initialize();' -Label "$version $loader client init"
        Assert-Contains -Path $metadata -Text '"entrypoints"' -Label "$version $loader entrypoint metadata"
        Assert-Contains -Path $metadata -Text '"fabricloader": ">=${fabric_loader_version}"' -Label "$version $loader loader requirement expansion"
        Assert-Contains -Path $metadata -Text '"java": ">=${java_version}"' -Label "$version $loader Java requirement expansion"
        Assert-Contains -Path $metadata -Text 'SaltsInventoryUpdateFabric' -Label "$version $loader main entrypoint metadata"
        Assert-Contains -Path $metadata -Text 'SaltsInventoryUpdateFabricClient' -Label "$version $loader client entrypoint metadata"
        Assert-Contains -Path $metadata -Text '"mixins"' -Label "$version $loader mixin metadata block"
        Assert-Contains -Path $metadata -Text '${mod_id}.mixins.json' -Label "$version $loader mixin metadata config"
    } else {
        Assert-Contains -Path $metadata -Text '[[mixins]]' -Label "$version $loader mixin metadata block"
        Assert-Contains -Path $metadata -Text 'config = "${mod_id}.mixins.json"' -Label "$version $loader mixin metadata config"
        if ($loader -eq 'forge') {
            $manifest = Join-Path $RepoRoot "versions\$version\$loader\src\main\resources\META-INF\MANIFEST.MF"
            Assert-Contains -Path $manifest -Text 'MixinConfigs: salts_inventory_update.mixins.json' -Label "$version $loader mixin manifest config"
        }
    }
}

foreach ($version in $versions) {
    $gestureScreen = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update\client\InventoryDesktopScreen.java"
    Assert-Contains -Path $gestureScreen -Text 'CREATIVE_TAB_PAGE_BUTTON_WIDTH = 11;' -Label "$version creative atlas uses complete 11-pixel button halves"
    Assert-Contains -Path $gestureScreen -Text 'enabled && hovered ? 2 * CREATIVE_TAB_PAGE_BUTTON_WIDTH : 0' -Label "$version creative hover atlas stride matches button width"
    Assert-Contains -Path $gestureScreen -Text 'next.x(), next.y(), CREATIVE_TAB_PAGE_BUTTON_WIDTH, 12' -Label "$version creative disabled next atlas stride matches button width"
    $lifecycleRoot = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update\mixin"
    $openerMixin = Join-Path $lifecycleRoot 'server\ChestOpenersCounterMixin.java'
    foreach ($block in @('ChestBlockEntity$1', 'BarrelBlockEntity$1', 'EnderChestBlockEntity$1')) {
        Assert-Contains -Path $openerMixin -Text $block -Label "$version detached ownership covers $block"
    }
    $enderMixin = Join-Path $lifecycleRoot 'server\ChestMenuEnderChestMixin.java'
    Assert-Contains -Path $enderMixin -Text 'DesktopContainerSessions.shouldCapture(player)' -Label "$version vanilla/disabled ender lifecycle remains native"
    Assert-Contains -Path $enderMixin -Text 'this.salts_inventory_update$enderChest.stopOpen(player)' -Label "$version closes the bound physical ender chest"
    Assert-Contains -Path $enderMixin -Text 'this.salts_inventory_update$enderChest.stillValid(player)' -Label "$version validates the bound physical ender chest"
    $lifecycleConfig = Join-Path $RepoRoot "versions\$version\common\src\main\resources\salts_inventory_update.mixins.json"
    Assert-Contains -Path $lifecycleConfig -Text 'server.ChestMenuEnderChestMixin' -Label "$version registers ender lifecycle on both loaders"
    Assert-Contains -Path $lifecycleConfig -Text 'accessor.PlayerEnderChestContainerAccessor' -Label "$version registers ender physical source accessor"
    Assert-NotMatches -Path $gestureScreen -Pattern 'handleSlotMouseClicked\(slotHit, event, doubleClick\)' -Label "$version ordinary slot clicks preserve previous-slot double-click identity"
    $gestureServer = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update\server\DesktopContainerSessions.java"
    Assert-Matches -Path $gestureScreen -Pattern '(?s)public void setSharedCarried\(.{0,1000}if \(copy\.isEmpty\(\) \|\| !ItemStack\.isSameItemSame(?:Tags|Components)\(this\.sharedCarried, copy\)\) \{\s*this\.clearSlotInteractionState\("carried-sync"\)' -Label "$version cursor count replies preserve held slot gestures"
    Assert-Matches -Path $gestureScreen -Pattern '(?s)private List<SlotHit> previewDragTargets\(.{0,600}targets\.size\(\) >= this\.sharedCarried\.getCount\(\)' -Label "$version drag targets follow the authoritative remaining count"
    Assert-Matches -Path $gestureScreen -Pattern '(?s)private void updateDragDistribution\(.{0,1600}if \(drag == null\) \{.{0,200}if \(SlotKey\.of\(hit\)\.equals\(SlotKey\.of\(pending\.hit\(\)\)\)\) \{\s*return;' -Label "$version movement inside the starting slot preserves ordinary clicks"
    Assert-Matches -Path $gestureScreen -Pattern '(?s)private void updateDragDistribution\(.{0,2200}drag\.add\(hit\);\s*this\.dragDistribution = drag;' -Label "$version drag activation waits until the next target is accepted"
    Assert-Contains -Path $gestureServer -Text 'preparePickupAllCarried(player, sessions,' -Label "$version double-click pickup resolves the authoritative cursor"
    Assert-Matches -Path $gestureServer -Pattern '(?s)private static void clickMenu\(.{0,1000}DesktopMenuBindings\.slot\(menu, slotIndex\) == null' -Label "$version server clicks accept validated logical upgrade slots"
    Assert-Matches -Path $gestureServer -Pattern '(?s)private static ItemStack serverSlotStack\(.{0,250}DesktopMenuBindings\.slot\(menu, slotIndex\)' -Label "$version server slot snapshots include upgrade slots"
    $leftMouseButton = if ($version -eq '26.3') { 'InputConstants\.MOUSE_BUTTON_LEFT' } else { '(?:org\.lwjgl\.glfw\.)?GLFW\.GLFW_MOUSE_BUTTON_LEFT' }
    Assert-JavaMethodMatches -Path $gestureScreen -SignaturePattern 'private boolean handleSlotMouseClicked\(\s*SlotHit hit,\s*MouseButtonEvent event,\s*boolean doubleClick(?:,\s*@Nullable SlotKey previousClickedSlotKey)?\s*\)' -Pattern "(?s)if \(vanillaDoubleClick && event\.button\(\) == $leftMouseButton && !isCraftingResultSlot\(hit\)\) \{.*this\.dispatchPickupAll\(hit\);" -Label "$version double-click dispatches authenticated cross-window collection"
}

# Sort-to-open-containers must remain available on every supported version/loader.
$sortAtlasReference = Join-Path $RepoRoot 'artwork\shared-resources\core\assets\salts_inventory_update\textures\gui\window_controls.png'
Assert-File -Path $sortAtlasReference -Label 'Shared sort control atlas' | Out-Null
$nativeControlAtlasReference = Join-Path $RepoRoot 'artwork\shared-resources\core\assets\salts_inventory_update\textures\gui\window_controls_native_view.png'
Assert-File -Path $nativeControlAtlasReference -Label 'Shared control atlas including Maximize' | Out-Null
foreach ($version in $versions) {
    $sortRoot = Join-Path $RepoRoot "versions\$version\fabric\src\main\java\com\salts_inventory_update"
    $sortScreen = Join-Path $sortRoot 'client\InventoryDesktopScreen.java'
    $sortClient = Join-Path $sortRoot 'client\DesktopContainerClient.java'
    $sortServer = Join-Path $sortRoot 'server\DesktopContainerSessions.java'
    $sortPackets = Join-Path $sortRoot 'network\DesktopPackets.java'
    $sortSlots = Join-Path $RepoRoot 'versions\native-shared\src\main\java\com\salts_inventory_update\internal\desktop\DesktopSortSlots.java'
    Assert-Contains -Path $sortScreen -Text 'SORT_CONTROL_TEXTURE_COLUMN = 10;' -Label "$version normal sort atlas column"
    Assert-Contains -Path $sortScreen -Text 'FORCE_SORT_CONTROL_TEXTURE_COLUMN = 11;' -Label "$version Shift sort atlas column"
    Assert-Contains -Path $sortScreen -Text 'CONTROL_TEXTURE_WIDTH = CONTROL_SIZE * 13;' -Label "$version control atlas includes the Maximize column"
    Assert-Contains -Path $sortScreen -Text '"textures/gui/window_controls_native_view.png"' -Label "$version controls use the shared Maximize atlas"
    Assert-JavaMethodMatches -Path $sortScreen -SignaturePattern 'private int controlTextureColumn\([^)]*\)' -Pattern 'case CLOSE -> this\.maximizeModifierHeld\(\) && this\.canMaximize\(window\) \? 12 : 2;' -Label "$version quick-move modifier selects Maximize instead of Close"
    Assert-Contains -Path $sortScreen -Text 'this.isShiftHeld() ? FORCE_SORT_CONTROL_TEXTURE_COLUMN : SORT_CONTROL_TEXTURE_COLUMN' -Label "$version live Shift sort icon"
    Assert-Contains -Path $sortScreen -Text 'window.persistentHidden' -Label "$version sort excludes unavailable windows"
    Assert-Contains -Path $sortClient -Text 'canSortWindows()' -Label "$version sort capability gate"
    Assert-Contains -Path $sortPackets -Text 'CAP_SORT_WINDOWS = 1L << 5;' -Label "$version sort capability bit"
    Assert-Contains -Path $sortPackets -Text 'record DesktopSortWindowsPayload(' -Label "$version sort request payload"
    Assert-Contains -Path $sortServer -Text 'DesktopSortWindowsPayload.TYPE' -Label "$version sort server registration"
    Assert-Contains -Path $sortServer -Text 'executeSortTransfers(' -Label "$version sort routing"
    Assert-Contains -Path $sortServer -Text 'sourceSlot.onQuickCraft(remainder, sourceBefore)' -Label "$version sort output accounting"
    Assert-Contains -Path $sortServer -Text 'sourceSlot.onTake(player, sourceBefore.copyWithCount(extractedCount))' -Label "$version sort extracted-stack callback"
    Assert-Contains -Path $sortServer -Text 'contents().stream().allMatch(ItemStack::isEmpty)' -Label "$version sort empty fallback uses initial contents"
    Assert-Contains -Path $sortSlots -Text 'menu instanceof AbstractFurnaceMenu) return index == 2;' -Label "$version furnace sort output only"
    Assert-Matches -Path $sortSlots -Pattern '(?s)menu instanceof BrewingStandMenu\)\) return storageSlot\(menu, slot\);.{0,270}return index >= 0 && index < 3;' -Label "$version brewing sort bottles only"
    $sortLang = Join-Path $RepoRoot "versions\$version\common\src\main\resources\assets\salts_inventory_update\lang\en_us.json"
    Assert-Contains -Path $sortLang -Text '"Sort into open containers"' -Label "$version normal sort tooltip"
    Assert-Contains -Path $sortLang -Text '"Force sort into open containers"' -Label "$version Shift sort tooltip"
    $sortAtlas = Join-Path $RepoRoot "versions\$version\common\src\main\resources\assets\salts_inventory_update\textures\gui\window_controls.png"
    if (Test-Path -LiteralPath $sortAtlas) {
        Add-Failure "$version contains a duplicate sort atlas; edit artwork/shared-resources/core instead"
    }
    if ($version -ne '26.3') {
        $sortLoader = if ($version -eq '1.20.1') { 'forge' } else { 'neoforge' }
        $sortCompat = Join-Path $RepoRoot "compatibility\versions\$version\$sortLoader\src\main\java\com\salts_inventory_update\compat\sophisticated\SophisticatedCoreCompat.java"
        Assert-Contains -Path $sortCompat -Text 'DesktopMenuBindings.registerStorage(menuType,' -Label "$version $sortLoader Sophisticated sort storage slots"
    }
}

if ($failures.Count -gt 0) {
    Write-Host "Source feature parity failed with $($failures.Count) issue(s)." -ForegroundColor Red
    exit 1
}

Write-Host 'Source feature parity passed.' -ForegroundColor Green
