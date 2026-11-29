$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $projectRoot
try {
    & .\gradlew.bat --no-daemon :app:assembleRelease
    if ($LASTEXITCODE -ne 0) { throw "Android build failed: $LASTEXITCODE" }
    $buildConfig = Get-Content -LiteralPath 'app\build.gradle.kts' -Raw
    $versionMatch = [regex]::Match($buildConfig, 'versionName\s*=\s*"([^"]+)"')
    if (!$versionMatch.Success) { throw 'versionName was not found in app/build.gradle.kts' }
    $version = $versionMatch.Groups[1].Value
    $releaseDir = Join-Path $projectRoot 'releases'
    New-Item -ItemType Directory -Force -Path $releaseDir | Out-Null
    $output = Join-Path $releaseDir "kartman-$version-arm64-v8a.apk"
    Copy-Item -LiteralPath (Join-Path $projectRoot 'app\build\outputs\apk\release\app-release.apk') -Destination $output
    Write-Output $output
} finally { Pop-Location }
