param(
    [ValidateSet('1.20.1','1.21.1','1.21.11','26.1.2','26.2','26.3')][string]$Minecraft,
    [ValidateSet('fabric','forge','neoforge')][string]$Loader,
    [ValidatePattern('^[a-z0-9-]+$')][string]$RunId,
    [switch]$Absent
)
$gradleWrapper = Join-Path (Join-Path $PSScriptRoot '../..') $(if ($IsLinux) { 'gradlew' } else { 'gradlew.bat' })
$ErrorActionPreference='Stop'
$repo=(Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
if (!$Absent) {
    & python (Join-Path $repo 'tools/prepare-mouse-tweaks-qa.py') --minecraft $Minecraft --loader $Loader
    if($LASTEXITCODE -ne 0){throw 'Mouse Tweaks fixture preparation failed'}
}
$argsList=@('-I','functional-tests/chest-close-qa.init.gradle','-PqaMouseTweaksOnly=true',
    "-PqaMouseTweaksAbsent=$($Absent.IsPresent)",
    "-PqaMinecraft=$Minecraft","-PqaLoader=$Loader","-PqaRunId=$RunId",'-PsaltsDesktopRunDiagnostics=false','-PsaltsDesktopRunTrace=false',
    ":${Minecraft}:${Loader}:runMouseTweaksQa",'--no-parallel','--max-workers=2','--console=plain')
$output=Join-Path $repo "build/mouse-tweaks/gameplay/$Minecraft-$Loader-$RunId"
New-Item -ItemType Directory -Path $output -Force | Out-Null
if(Test-Path -LiteralPath (Join-Path $output 'results.json')){throw 'Choose a fresh run ID'}
Push-Location -LiteralPath $repo
try{
    & $gradleWrapper @argsList *> (Join-Path $output 'launch.log')
    if($LASTEXITCODE -ne 0){throw "Mouse Tweaks launch failed: $output"}
    $report=Get-Content -LiteralPath (Join-Path $output 'results.json') -Raw | ConvertFrom-Json
    $staged = Get-Content -LiteralPath (Join-Path $output 'staged-artifacts.json') -Raw | ConvertFrom-Json
    $passed = @($report.results | Where-Object { $_.status -eq 'PASS' } | ForEach-Object { $_.name })
    $required = @('mouse-tweaks-installed-as-requested', 'optional-screen-adapter')
    if ($Absent) {
        $required += @('standalone-normal-pickup-server-conservation', 'standalone-normal-return-server-conservation',
            'standalone-shift-transfer-server-conservation', 'standalone-shift-keeps-core-hotbar-destination')
    } else {
        $required += @('native-lmb-collect-server-conservation', 'upstream-wheel-config-respected-server-conservation',
            'api-virtual-slot-ignored', 'craft-output-consumed-once')
        if ($Minecraft -eq '1.20.1') {
            $required += @('mt-batch-stale-source', 'batch-invalid-source-rejected-before-first-click')
        }
        if ($Minecraft -eq '1.21.11' -or $Minecraft -like '26.*') {
            $required += @('mt-vanilla-wheel-server', 'mt-vanilla-wheel-restored')
        }
    }
    foreach ($name in $required) {
        if ($name -notin $passed) { throw "Missing Mouse Tweaks check $name in $output" }
    }
    if($report.failures -ne 0 -or $report.scope -ne 'mouse-tweaks-core-only' -or
        $staged.absent -ne $Absent.IsPresent -or [bool]$report.loadedMods.mousetweaks -eq $Absent.IsPresent -or
        $report.loadedMods.salts_inventory_compat -or $report.loadedMods.salts_inventory_controlify -or $report.coreCodeSource -notmatch '\.jar'){
        throw "Mouse Tweaks gameplay failed: $output"
    }
    Write-Output "Mouse Tweaks PASS $Minecraft/$Loader ($($report.results.Count) records): $output"
}finally{Pop-Location}
