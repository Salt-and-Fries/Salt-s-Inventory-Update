param(
    [switch] $Runtime,
    [string] $Target,
    [int] $TimeoutSeconds = 180,
    [string] $RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path,
    [string] $ResultsDir = '',
    [ValidatePattern('^[a-z0-9-]+$')][string] $RunId = ('functional-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
)

$gradleWrapper = Join-Path $RepoRoot $(if ($IsLinux) { 'gradlew' } else { 'gradlew.bat' })
$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($ResultsDir)) {
    $ResultsDir = Join-Path $RepoRoot 'functional-tests\results'
}
New-Item -ItemType Directory -Force -Path $resultsDir | Out-Null

& (Join-Path $PSScriptRoot 'Test-SourceFeatureParity.ps1') -RepoRoot $RepoRoot
if (-not $?) {
    throw "Test-SourceFeatureParity.ps1 failed"
}

function Invoke-FunctionalClientRun {
    param(
        [hashtable] $Entry,
        [int] $TimeoutSeconds,
        [string] $ResultsDir
    )

    $slug = "$($Entry.Version)-$($Entry.Loader)" -replace '[^A-Za-z0-9.-]', '-'
    $smokeProfile = "$RunId-$slug".ToLowerInvariant() -replace '[^a-z0-9-]', '-'
    $stdout = Join-Path $ResultsDir "$slug.out.log"
    $stderr = Join-Path $ResultsDir "$slug.err.log"
    Remove-Item -LiteralPath $stdout, $stderr -ErrorAction SilentlyContinue

    $oldEnabled = $env:SIU_FUNCTIONAL_TESTS
    $oldExit = $env:SIU_FUNCTIONAL_TEST_EXIT
    $oldLoader = $env:SIU_FUNCTIONAL_TEST_LOADER
    $env:SIU_FUNCTIONAL_TESTS = 'true'
    $env:SIU_FUNCTIONAL_TEST_EXIT = 'true'
    $env:SIU_FUNCTIONAL_TEST_LOADER = $Entry.Loader

    try {
        Write-Host "Launching $($Entry.Version) $($Entry.Loader) functional runtime..." -ForegroundColor Cyan
        $platform = if ($IsLinux) { @{} } else { @{ WindowStyle = 'Hidden' } }
        $process = Start-Process -FilePath $gradleWrapper @platform `
            -ArgumentList @('--no-daemon', '-PincludeFunctionalTests=true', '-PsaltsSmokeRun=true', "-PsaltsSmokeProfile=$smokeProfile", $Entry.Task, '--console=plain') `
            -RedirectStandardOutput $stdout `
            -RedirectStandardError $stderr `
            -PassThru

        $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
        $summary = $null
        while ((Get-Date) -lt $deadline) {
            Start-Sleep -Seconds 2
            $combined = ''
            if (Test-Path -LiteralPath $stdout) {
                $combined += Get-Content -LiteralPath $stdout -Raw
            }
            if (Test-Path -LiteralPath $stderr) {
                $combined += "`n" + (Get-Content -LiteralPath $stderr -Raw)
            }

            $summary = [regex]::Match($combined, 'SIU_FUNCTIONAL_TEST_SUMMARY status=(PASS|FAIL)[^\r\n]*')
            if ($summary.Success) {
                break
            }

            if ($process.HasExited) {
                break
            }
        }

        if (!$process.HasExited) { $process.Kill($true) }

        if (-not $summary -or -not $summary.Success) {
            throw "No SIU_FUNCTIONAL_TEST_SUMMARY found for $($Entry.Version) $($Entry.Loader). Logs: $stdout $stderr"
        }

        Write-Host $summary.Value -ForegroundColor Green
        if ($summary.Groups[1].Value -ne 'PASS') {
            throw "Functional runtime failed for $($Entry.Version) $($Entry.Loader). Logs: $stdout $stderr"
        }
    } finally {
        $env:SIU_FUNCTIONAL_TESTS = $oldEnabled
        $env:SIU_FUNCTIONAL_TEST_EXIT = $oldExit
        $env:SIU_FUNCTIONAL_TEST_LOADER = $oldLoader
    }
}

Push-Location $RepoRoot
try {
    if ($Target -and !$Runtime) { throw 'Target selection requires -Runtime' }
    if (!$Target) {
        & $gradleWrapper --no-daemon -PincludeFunctionalTests=true functionalTestCompile --console=plain
        if ($LASTEXITCODE -ne 0) {
            throw "functionalTestCompile failed with exit code $LASTEXITCODE"
        }
    }

    if (-not $Runtime) {
        Write-Host 'Compile/static checks completed. Pass -Runtime to launch each client and run the in-game harness.' -ForegroundColor Green
        exit 0
    }

    $matrix = @(
        @{ Version = '1.20.1'; Loader = 'fabric'; Task = ':1.20.1:fabric:runClient' },
        @{ Version = '1.20.1'; Loader = 'forge'; Task = ':1.20.1:forge:runClient' },
        @{ Version = '1.21.1'; Loader = 'fabric'; Task = ':1.21.1:fabric:runClient' },
        @{ Version = '1.21.1'; Loader = 'neoforge'; Task = ':1.21.1:neoforge:runClient' },
        @{ Version = '1.21.11'; Loader = 'fabric'; Task = ':1.21.11:fabric:runClient' },
        @{ Version = '1.21.11'; Loader = 'neoforge'; Task = ':1.21.11:neoforge:runClient' },
        @{ Version = '26.1.2'; Loader = 'fabric'; Task = ':26.1.2:fabric:runClient' },
        @{ Version = '26.1.2'; Loader = 'neoforge'; Task = ':26.1.2:neoforge:runClient' },
        @{ Version = '26.2'; Loader = 'fabric'; Task = ':26.2:fabric:runClient' },
        @{ Version = '26.2'; Loader = 'neoforge'; Task = ':26.2:neoforge:runClient' },
        @{ Version = '26.3'; Loader = 'fabric'; Task = ':26.3:fabric:runClient' },
        @{ Version = '26.3'; Loader = 'neoforge'; Task = ':26.3:neoforge:runClient' }
    )

    if ($Target) {
        $matrix = @($matrix | Where-Object { "$($_.Version):$($_.Loader)" -eq $Target })
        if ($matrix.Count -ne 1) { throw "Unknown functional target $Target" }
    }
    foreach ($entry in $matrix) {
        Invoke-FunctionalClientRun -Entry $entry -TimeoutSeconds $TimeoutSeconds -ResultsDir $resultsDir
    }
} finally {
    Pop-Location
}
