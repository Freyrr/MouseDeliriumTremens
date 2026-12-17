# Builds the release files for MouseDeliriumTremens into target\release:
#   MouseDeliriumTremens.jar
#   MouseDeliriumTremens-windows.zip  (EXE + scheduling guide + logging.properties + LICENSE)
# Asset names carry no version, so .../releases/latest/download/<name> links always point to the newest release.
# Requires Maven, a JDK 9+ and Launch4j (default install path below).

param(
    [string]$Launch4j = "${env:ProgramFiles(x86)}\Launch4j\launch4jc.exe"
)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

[xml]$pom = Get-Content pom.xml
$version = $pom.project.version
Write-Host "Building MouseDeliriumTremens $version"

mvn -q clean package
if ($LASTEXITCODE -ne 0) { throw "Maven build failed" }

& $Launch4j launch4j_config\launch4j_config_file.xml
if ($LASTEXITCODE -ne 0) { throw "Launch4j failed" }

$out = 'target\release'
$stage = 'target\release\zip'
New-Item -ItemType Directory -Force $stage | Out-Null

Copy-Item target\MouseDeliriumTremens.jar $out
Copy-Item target\MouseDeliriumTremens.exe, README.docx, LICENSE, logging.properties $stage
Compress-Archive -Path "$stage\*" -DestinationPath "$out\MouseDeliriumTremens-windows.zip" -Force
Remove-Item -Recurse -Force $stage

Get-ChildItem $out | Format-Table Name, Length
