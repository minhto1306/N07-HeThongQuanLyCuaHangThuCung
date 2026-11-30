<#
.SYNOPSIS
    Kiem tra nhanh truoc khi mo Pull Request (Compile Java + Check ranh gioi Shared Kernel).
.EXAMPLE
    powershell -ExecutionPolicy Bypass -File scripts/check_pr.ps1
#>
param(
    [string]$BaseBranch = "origin/develop"
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $RepoRoot

try {
    Write-Host "=== 1. Kiem tra Compile Java (UTF-8) ===" -ForegroundColor Cyan
    $OutDir = Join-Path $RepoRoot ".out_check"
    if (Test-Path $OutDir) { Remove-Item $OutDir -Recurse -Force }
    New-Item -ItemType Directory -Path $OutDir | Out-Null

    $JavaFiles = Get-ChildItem -Path (Join-Path $RepoRoot "src") -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
    $ArgFile = Join-Path $OutDir "sources.txt"
    $JavaFiles | Out-File -FilePath $ArgFile -Encoding ascii

    $Jars = (Get-ChildItem -Path (Join-Path $RepoRoot "lib") -Filter "*.jar" | ForEach-Object { $_.FullName }) -join ";"
    javac -encoding UTF-8 -cp $Jars -d $OutDir "@$ArgFile"
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[FAIL] Loi compile Java! Sua het loi truoc khi mo PR." -ForegroundColor Red
        exit 1
    }
    Write-Host "[OK] Compile thanh cong $($JavaFiles.Count) file Java." -ForegroundColor Green

    Write-Host "`n=== 2. Kiem tra Pham vi File (so voi $BaseBranch) ===" -ForegroundColor Cyan
    $Branch = (git rev-parse --abbrev-ref HEAD).Trim()
    $ChangedFiles = git diff --name-only "$BaseBranch...HEAD" 2>$null
    if (-not $ChangedFiles) {
        $ChangedFiles = git status --short | ForEach-Object { ($_ -split "\s+")[-1] }
    }

    $SharedPatterns = @(
        "^src/entity/",
        "^src/utils/",
        "^src/run/Main\.java$",
        "^src/gui/MainDashboard\.java$",
        "^sql/",
        "^lib/",
        "^\.classpath$",
        "^\.project$"
    )

    $Violations = @()
    foreach ($f in $ChangedFiles) {
        foreach ($p in $SharedPatterns) {
            if ($f -match $p) { $Violations += $f; break }
        }
    }

    if ($Violations.Count -gt 0 -and $Branch -notin @("develop", "main")) {
        Write-Host "[CANH BAO] Nhanh '$Branch' co sua file trong Shared Kernel:" -ForegroundColor Yellow
        $Violations | ForEach-Object { Write-Host "  - $_" -ForegroundColor Yellow }
        Write-Host "Hay xac nhan voi Tech Lead truoc khi tao PR." -ForegroundColor Yellow
    } else {
        Write-Host "[OK] Khong phat hien sua leo sang Shared Kernel." -ForegroundColor Green
    }
}
finally {
    if (Test-Path (Join-Path $RepoRoot ".out_check")) {
        Remove-Item (Join-Path $RepoRoot ".out_check") -Recurse -Force -ErrorAction SilentlyContinue
    }
    Pop-Location
}
