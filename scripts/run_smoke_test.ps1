$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
$OutDir = Join-Path $RepoRoot ".out_smoke"
if (Test-Path $OutDir) { Remove-Item $OutDir -Recurse -Force }
New-Item -ItemType Directory -Path $OutDir | Out-Null

try {
    $JavaFiles = Get-ChildItem (Join-Path $RepoRoot "src") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
    $ArgFile = Join-Path $OutDir "sources.txt"
    $JavaFiles + (Join-Path $PSScriptRoot "SmokeTest.java") | Out-File $ArgFile -Encoding ascii
    $Jars = (Get-ChildItem (Join-Path $RepoRoot "lib") -Filter "*.jar" | ForEach-Object { $_.FullName }) -join ";"

    javac -encoding UTF-8 -cp $Jars -d $OutDir "@$ArgFile"
    if ($LASTEXITCODE -ne 0) { exit 1 }

    Push-Location $RepoRoot
    try {
        java "-Dfile.encoding=UTF-8" -cp "$OutDir;$Jars" SmokeTest
    } finally {
        Pop-Location
    }
} finally {
    if (Test-Path $OutDir) { Remove-Item $OutDir -Recurse -Force -ErrorAction SilentlyContinue }
}
