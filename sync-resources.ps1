# sync-resources.ps1 - Run this after any template/CSS change
# Copies src/main/resources to target/classes instantly (no Maven needed)
param()
$base = Split-Path $PSScriptRoot -Parent
$src  = "$PSScriptRoot\src\main\resources"
$tgt  = "$PSScriptRoot\target\classes"

$items = @(
    "static\css\style.css",
    "templates\user\dashboard.html",
    "templates\user\expenses.html",
    "templates\user\income.html",
    "templates\user\budget.html",
    "templates\user\categories.html",
    "templates\user\savings.html",
    "templates\user\ai-insights.html",
    "templates\user\notifications.html",
    "templates\user\profile.html",
    "templates\user\subscription.html",
    "templates\admin\dashboard.html",
    "templates\admin\users.html",
    "templates\admin\user-detail.html",
    "templates\fragments\sidebar.html",
    "templates\auth\login.html",
    "templates\auth\register.html"
)

$copied = 0
foreach ($item in $items) {
    $s = Join-Path $src $item
    $t = Join-Path $tgt $item
    if ((Test-Path $s) -and (Test-Path $t)) {
        $sm = (Get-Item $s).LastWriteTime
        $tm = (Get-Item $t).LastWriteTime
        if ($sm -gt $tm) {
            Copy-Item $s $t -Force
            Write-Host "  Updated: $item"
            $copied++
        }
    }
}
Write-Host "Sync complete. $copied file(s) updated. Press Ctrl+Shift+R in browser."
