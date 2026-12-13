<#
  Dragonhearth modpack builder (run on the host PC).

  What it does:
    1. Looks up every pinned mod version in modrinth-mods.txt on Modrinth (exact files + hashes).
    2. Builds output\Dragonhearth-<version>.mrpack  -> friends drag this into the Modrinth App.
    3. Builds a ready-to-run server folder: portable Java 21, NeoForge, server-side mods,
       CurseForge-only mods, start script, server.properties.

  Safe to re-run: it reuses downloads it already has and refreshes the server's mods folder.
  Your world, configs and server.properties are never deleted.
#>
param(
    [string]$ServerDir = (Join-Path $env:USERPROFILE 'MinecraftServers\Dragonhearth'),
    [int]$ServerRamGB = 8,
    [switch]$SkipServer
)

$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'   # makes downloads much faster in Windows PowerShell
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem

$PackName    = 'Dragonhearth'
$PackVersion = '0.1.5'
$McVersion   = '1.21.1'
$NeoForge    = '21.1.266'
$Here        = $PSScriptRoot
$OutDir      = Join-Path $Here 'output'
$Cache       = Join-Path $Here 'work\cache'
$Headers     = @{ 'User-Agent' = 'Dragonhearth-modpack-builder/0.1 (BlueLaVaa)' }
$Utf8NoBom   = New-Object System.Text.UTF8Encoding $false

New-Item -ItemType Directory -Force -Path $OutDir, $Cache | Out-Null

function Step($msg) { Write-Host ''; Write-Host "==> $msg" -ForegroundColor Cyan }

function Get-Hash($path, $algo) { (Get-FileHash -LiteralPath $path -Algorithm $algo).Hash.ToLowerInvariant() }

function Get-CachedFile($url, $fileName, $sha1) {
    # [ ] in file names are wildcards to PowerShell, so the cache copy uses a safe name
    $dest = Join-Path $Cache ($fileName -replace '[\[\]]', '_')
    if ((Test-Path -LiteralPath $dest) -and (-not $sha1 -or (Get-Hash $dest 'SHA1') -eq $sha1)) { return $dest }
    for ($try = 1; $try -le 3; $try++) {
        try {
            Invoke-WebRequest -Uri $url -OutFile $dest -Headers $Headers -UseBasicParsing
            if (-not $sha1 -or (Get-Hash $dest 'SHA1') -eq $sha1) { return $dest }
            Write-Warning "Hash mismatch for $fileName (attempt $try)"
        } catch { Write-Warning "Download failed for $fileName (attempt $try): $($_.Exception.Message)" }
        Start-Sleep -Seconds 2
    }
    throw "Could not download $fileName from $url"
}

function Read-ListFile($name) {
    Get-Content (Join-Path $Here $name) | Where-Object { $_.Trim() -and -not $_.TrimStart().StartsWith('#') }
}

# ---------------------------------------------------------------- 1. Resolve Modrinth versions
Step 'Looking up pinned mod versions on Modrinth'
$pinned = Read-ListFile 'modrinth-mods.txt' | ForEach-Object {
    $p = $_ -split '\s+'; [pscustomobject]@{ Slug = $p[0]; VersionId = $p[1] }
}
$versions = @()
for ($i = 0; $i -lt $pinned.Count; $i += 40) {
    $chunk = $pinned[$i..([Math]::Min($i + 39, $pinned.Count - 1))]
    $ids = '["' + (($chunk | ForEach-Object VersionId) -join '","') + '"]'
    $versions += Invoke-RestMethod -Uri ("https://api.modrinth.com/v2/versions?ids=" + [uri]::EscapeDataString($ids)) -Headers $Headers
}
if ($versions.Count -ne $pinned.Count) {
    $found = $versions | ForEach-Object id
    $missing = $pinned | Where-Object { $found -notcontains $_.VersionId } | ForEach-Object Slug
    throw "Modrinth did not return these versions: $($missing -join ', ')"
}
$projIds = '["' + (($versions | ForEach-Object project_id | Select-Object -Unique) -join '","') + '"]'
$projects = @{}
$projList = Invoke-RestMethod -Uri ("https://api.modrinth.com/v2/projects?ids=" + [uri]::EscapeDataString($projIds)) -Headers $Headers
foreach ($p in $projList) { $projects[$p.id] = $p }

function Env-Value($side) { if ($side -eq 'unsupported') { 'unsupported' } else { 'required' } }

$files = New-Object System.Collections.ArrayList
foreach ($v in $versions) {
    $proj = $projects[$v.project_id]
    $f = ($v.files | Where-Object primary | Select-Object -First 1); if (-not $f) { $f = $v.files[0] }
    $folder = switch ($proj.project_type) { 'shader' { 'shaderpacks' } 'resourcepack' { 'resourcepacks' } default { 'mods' } }
    [void]$files.Add([ordered]@{
        path      = "$folder/$($f.filename)"
        hashes    = [ordered]@{ sha1 = $f.hashes.sha1; sha512 = $f.hashes.sha512 }
        # Every file goes on players' PCs too: "server-only" mods (worldgen, structures, libraries)
        # are still needed for single-player worlds and by mods like Terralith.
        env       = [ordered]@{ client = 'required'; server = (Env-Value $proj.server_side) }
        downloads = @($f.url)
        fileSize  = [long]$f.size
    })
}
Write-Host "  $($files.Count) files from Modrinth"

# ---------------------------------------------------------------- 2. GitHub-hosted files
Step 'Fetching GitHub-hosted files (Petrichor, Cascades terrain)'
foreach ($line in Read-ListFile 'github-files.txt') {
    $path, $url = $line -split '\|', 2
    $local = Get-CachedFile $url (Split-Path $path -Leaf) $null
    [void]$files.Add([ordered]@{
        path      = $path
        hashes    = [ordered]@{ sha1 = (Get-Hash $local 'SHA1'); sha512 = (Get-Hash $local 'SHA512') }
        env       = [ordered]@{ client = 'required'; server = 'required' }
        downloads = @($url)
        fileSize  = (Get-Item $local).Length
    })
    Write-Host "  $path"
}

# ---------------------------------------------------------------- 3. Write the .mrpack
Step 'Building the .mrpack'
$index = [ordered]@{
    formatVersion = 1
    game          = 'minecraft'
    versionId     = $PackVersion
    name          = $PackName
    summary       = 'Dragons, colonies, bosses and strange terrain. Run "Add CurseForge Mods.bat" after importing.'
    files         = $files.ToArray()
    dependencies  = [ordered]@{ minecraft = $McVersion; neoforge = $NeoForge }
}
$json = $index | ConvertTo-Json -Depth 10
$mrpack = Join-Path $OutDir "$PackName-$PackVersion.mrpack"
if (Test-Path $mrpack) { Remove-Item $mrpack }
$zip = [System.IO.Compression.ZipFile]::Open($mrpack, 'Create')
try {
    $entry = $zip.CreateEntry('modrinth.index.json')
    $w = New-Object System.IO.StreamWriter($entry.Open(), $Utf8NoBom); $w.Write($json); $w.Close()
    $overrides = Join-Path $Here 'overrides'
    if (Test-Path $overrides) {
        Get-ChildItem $overrides -Recurse -File | ForEach-Object {
            $rel = $_.FullName.Substring($overrides.Length + 1).Replace('\', '/')
            [void][System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, "overrides/$rel")
        }
    }
} finally { $zip.Dispose() }
Write-Host "  Wrote $mrpack" -ForegroundColor Green

# Friend kit next to the pack
Copy-Item (Join-Path $Here 'Add-CurseForge-Mods.ps1'), (Join-Path $Here 'Add CurseForge Mods.bat'), (Join-Path $Here 'curseforge-mods.txt') $OutDir -Force

if ($SkipServer) { Write-Host 'Skipping server (-SkipServer).'; return }

# ---------------------------------------------------------------- 4. Server: Java + NeoForge
Step "Setting up the server in $ServerDir"
New-Item -ItemType Directory -Force -Path $ServerDir | Out-Null
$javaDir = Join-Path $ServerDir 'java'
$java = Get-ChildItem $javaDir -Recurse -Filter java.exe -ErrorAction SilentlyContinue | Where-Object { $_.DirectoryName -like '*\bin' } | Select-Object -First 1
if (-not $java) {
    Write-Host '  Downloading portable Java 21 (Eclipse Temurin)...'
    $jre = Join-Path $Cache 'temurin21-jre.zip'
    Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jre/hotspot/normal/eclipse?project=jdk' -OutFile $jre -Headers $Headers -UseBasicParsing
    Expand-Archive -Path $jre -DestinationPath $javaDir -Force
    $java = Get-ChildItem $javaDir -Recurse -Filter java.exe | Where-Object { $_.DirectoryName -like '*\bin' } | Select-Object -First 1
}
$javaExe = $java.FullName
Write-Host "  Java: $javaExe"

$argsFile = Join-Path $ServerDir "libraries\net\neoforged\neoforge\$NeoForge\win_args.txt"
if (-not (Test-Path $argsFile)) {
    Write-Host "  Installing NeoForge $NeoForge server (takes a minute)..."
    $installer = Get-CachedFile "https://maven.neoforged.net/releases/net/neoforged/neoforge/$NeoForge/neoforge-$NeoForge-installer.jar" "neoforge-$NeoForge-installer.jar" $null
    Push-Location $ServerDir
    try { & $javaExe -jar $installer --installServer $ServerDir | Out-Null } finally { Pop-Location }
    if (-not (Test-Path $argsFile)) { throw 'NeoForge server install failed.' }
}

# ---------------------------------------------------------------- 5. Server mods
Step 'Copying server-side mods'
$modsDir = Join-Path $ServerDir 'mods'
New-Item -ItemType Directory -Force -Path $modsDir | Out-Null
Get-ChildItem $modsDir -Filter *.jar | Remove-Item -Force   # refresh: keeps the folder exactly in sync with the pack
$n = 0
foreach ($f in $files) {
    if ($f.env.server -eq 'unsupported') { continue }
    $local = Get-CachedFile $f.downloads[0] (Split-Path $f.path -Leaf) $f.hashes.sha1
    $dest = Join-Path $ServerDir ($f.path.Replace('/', '\'))
    New-Item -ItemType Directory -Force -Path (Split-Path $dest) | Out-Null
    [IO.File]::Copy($local, $dest, $true); $n++
}
Write-Host "  $n Modrinth/GitHub files copied"

Step 'Downloading CurseForge-only mods for the server'
& (Join-Path $Here 'Add-CurseForge-Mods.ps1') -ModsDir $modsDir -NoPause
if ($LASTEXITCODE -and $LASTEXITCODE -ne 0) { throw 'Some CurseForge mods failed to download (see above).' }

# ---------------------------------------------------------------- 5b. Pack settings (overrides) on the server
$overridesDir = Join-Path $Here 'overrides'
if (Test-Path $overridesDir) {
    Step 'Copying pack settings to the server'
    Get-ChildItem $overridesDir -Recurse -File | ForEach-Object {
        $rel = $_.FullName.Substring($overridesDir.Length + 1)
        $dest = Join-Path $ServerDir $rel
        New-Item -ItemType Directory -Force -Path (Split-Path $dest) | Out-Null
        [IO.File]::Copy($_.FullName, $dest, $true)
    }
}

# ---------------------------------------------------------------- 6. Server config files
Step 'Writing server settings'
$jvm = @(
    "-Xms4G", "-Xmx${ServerRamGB}G",
    "-XX:+UseG1GC", "-XX:+ParallelRefProcEnabled", "-XX:MaxGCPauseMillis=200",
    "-XX:+UnlockExperimentalVMOptions", "-XX:+DisableExplicitGC", "-XX:+AlwaysPreTouch",
    "-XX:G1NewSizePercent=30", "-XX:G1MaxNewSizePercent=40", "-XX:G1HeapRegionSize=8M",
    "-XX:G1ReservePercent=20", "-XX:InitiatingHeapOccupancyPercent=15"
) -join "`r`n"
[IO.File]::WriteAllText((Join-Path $ServerDir 'user_jvm_args.txt'), $jvm + "`r`n", $Utf8NoBom)

$start = @"
@echo off
title Dragonhearth server
cd /d "%~dp0"
"$javaExe" @user_jvm_args.txt @libraries/net/neoforged/neoforge/$NeoForge/win_args.txt nogui
echo.
echo Server stopped.
pause
"@
[IO.File]::WriteAllText((Join-Path $ServerDir 'Start Server.bat'), $start, (New-Object System.Text.ASCIIEncoding))

$props = Join-Path $ServerDir 'server.properties'
if (-not (Test-Path $props)) {
    @"
motd=Dragonhearth
max-players=6
difficulty=normal
allow-flight=true
view-distance=10
simulation-distance=8
spawn-protection=0
enable-command-block=false
online-mode=true
white-list=true
enforce-whitelist=true
"@ | Set-Content -Path $props -Encoding ASCII
    Write-Host '  server.properties created (whitelist on; flying allowed so dragon riders are not kicked)'
}

$eula = Join-Path $ServerDir 'eula.txt'
if (-not ((Test-Path $eula) -and (Select-String -Path $eula -Pattern 'eula=true' -Quiet))) {
    Write-Host ''
    Write-Host 'Minecraft servers require you to accept the Minecraft EULA: https://aka.ms/MinecraftEULA' -ForegroundColor Yellow
    $answer = Read-Host 'Do you accept it? Type yes to accept'
    if ($answer -eq 'yes') { Set-Content -Path $eula -Value 'eula=true' -Encoding ASCII }
    else { Write-Host '  Not accepted. The server will not start until eula.txt says eula=true.' -ForegroundColor Yellow }
}

Step 'Done'
Write-Host "  Pack for friends : $mrpack"
Write-Host "  Server folder    : $ServerDir  (double-click 'Start Server.bat')"
