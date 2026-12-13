<#
  Adds the Dragonhearth mods that are only published on CurseForge
  (MineColonies and its libraries, Twilight Forest, and a few addons).
  Files are downloaded straight from CurseForge's own servers.

  Friends: import the .mrpack into the Modrinth App first, then double-click
  "Add CurseForge Mods.bat". It finds your Dragonhearth instance automatically.
#>
param(
    [string]$ModsDir,
    [switch]$NoPause
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$Headers = @{ 'User-Agent' = 'Mozilla/5.0 (Dragonhearth modpack helper)' }

function Done($code) {
    if (-not $NoPause) { Write-Host ''; Read-Host 'Press Enter to close' | Out-Null }
    exit $code
}

# --- Find the Modrinth App instance's mods folder
if (-not $ModsDir) {
    $roots = @("$env:APPDATA\ModrinthApp\profiles", "$env:APPDATA\com.modrinth.theseus\profiles") | Where-Object { Test-Path $_ }
    $candidates = foreach ($r in $roots) { Get-ChildItem $r -Directory | Where-Object { $_.Name -like '*Dragonhearth*' } }
    $candidates = @($candidates | Sort-Object LastWriteTime -Descending)
    if ($candidates.Count -ge 1) {
        $ModsDir = Join-Path $candidates[0].FullName 'mods'
        Write-Host "Found your Dragonhearth instance: $($candidates[0].FullName)"
    } else {
        Write-Host 'Could not find a Dragonhearth instance in the Modrinth App.' -ForegroundColor Yellow
        Write-Host 'In the Modrinth App: open the instance > ... menu > Open folder, then copy that folder path.'
        $p = Read-Host 'Paste the instance folder path here'
        $ModsDir = Join-Path $p.Trim('"', ' ') 'mods'
    }
}
New-Item -ItemType Directory -Force -Path $ModsDir | Out-Null

# --- Download each file
$list = Get-Content (Join-Path $PSScriptRoot 'curseforge-mods.txt') | Where-Object { $_.Trim() -and -not $_.StartsWith('#') }
$failed = @()
foreach ($line in $list) {
    $name, $page, $id, $file = $line -split '\|'
    $dest = Join-Path $ModsDir $file
    if (Test-Path $dest) { Write-Host "  already have $name"; continue }
    $a = [int]([math]::Floor([int]$id / 1000)); $b = [int]$id % 1000
    $enc = [uri]::EscapeDataString($file)
    $ok = $false
    foreach ($host_ in 'mediafilez.forgecdn.net', 'edge.forgecdn.net') {
        try {
            Invoke-WebRequest -Uri "https://$host_/files/$a/$b/$enc" -OutFile $dest -Headers $Headers -UseBasicParsing
            $bytes = [IO.File]::ReadAllBytes($dest)
            if ($bytes.Length -gt 1000 -and $bytes[0] -eq 0x50 -and $bytes[1] -eq 0x4B) { $ok = $true; break }
        } catch { }
        Remove-Item $dest -ErrorAction SilentlyContinue
    }
    if ($ok) { Write-Host "  added $name" -ForegroundColor Green }
    else { Write-Host "  FAILED $name" -ForegroundColor Red; $failed += "$name -> $page/files/$id  (save $file into $ModsDir)" }
}

# Remove older copies of these mods left over from a previous version of the pack
$wanted = $list | ForEach-Object { ($_ -split '\|')[3] }
$prefixes = 'minecolonies-1', 'structurize-', 'blockui-', 'domum-ornamentum-', 'domum_ornamentum-', 'multipiston-', 'twilightforest-', 'MineColonies_Tweaks-', 'MineColonies_Compatibility-', 'createcolonies-', 'minecolonies-mages-', 'cataclysm_of_chaos'
Get-ChildItem $ModsDir -Filter *.jar | Where-Object {
    $n = $_.Name; ($wanted -notcontains $n) -and ($prefixes | Where-Object { $n.StartsWith($_) })
} | ForEach-Object { Write-Host "  removing old $($_.Name)"; Remove-Item $_.FullName }

if ($failed.Count) {
    Write-Host ''
    Write-Host 'Some downloads failed. Download these by hand from CurseForge and put them in your mods folder:' -ForegroundColor Yellow
    $failed | ForEach-Object { Write-Host "  $_" }
    Done 1
}
Write-Host ''
Write-Host 'All CurseForge mods are in place. You can launch Dragonhearth now.' -ForegroundColor Green
Done 0
