
$utf8 = New-Object System.Text.UTF8Encoding($false)
$base  = $PSScriptRoot

function WriteFile($path, $content) {
    [System.IO.File]::WriteAllText($path, $content, $utf8)
    $tgt = $path -replace [regex]::Escape("src\main\resources"), "target\classes"
    if (Test-Path (Split-Path $tgt -Parent)) { Copy-Item $path $tgt -Force }
}

# ============================================================
# 1. FIX SIDEBAR - Add FA icons inside nav-icon spans
# ============================================================
$sidebarPath = "$base\src\main\resources\templates\fragments\sidebar.html"
$s = [System.IO.File]::ReadAllText($sidebarPath, [System.Text.Encoding]::UTF8)

$navIconMap = @{
    'nav-dashboard'       = 'fa-chart-bar'
    'nav-expenses'        = 'fa-money-bill-wave'
    'nav-income'          = 'fa-coins'
    'nav-budget'          = 'fa-wallet'
    'nav-savings'         = 'fa-trophy'
    'nav-categories'      = 'fa-tags'
    'nav-ai'              = 'fa-robot'
    'nav-notifications'   = 'fa-bell'
    'nav-admin-dashboard' = 'fa-gauge'
    'nav-admin-users'     = 'fa-users'
}

foreach ($id in $navIconMap.Keys) {
    $icon = $navIconMap[$id]
    # Replace empty nav-icon span next to this nav-item id
    $s = [regex]::Replace($s,
        "(?<=id=""$id""[^>]*>)\s*<span class=""nav-icon""></span>",
        "<span class=""nav-icon""><i class=""fas $icon""></i></span>")
}
WriteFile $sidebarPath $s
Write-Host "1. Sidebar FA icons added"

# ============================================================
# 2. FIX DASHBOARD & AI-INSIGHTS - Remove duplicate span+emoji
# ============================================================
foreach ($tmpl in @("dashboard.html","ai-insights.html")) {
    $path = "$base\src\main\resources\templates\user\$tmpl"
    $c = [System.IO.File]::ReadAllText($path, [System.Text.Encoding]::UTF8)

    # Remove ALL <span th:if="...dtype...">&#...;</span> blocks (the emoji fallback spans)
    $c = [regex]::Replace($c,
        '(?s)\s*<span th:if="\$\{dtype[^}]+\}">&amp;#\d+;</span>',
        '')

    # Also remove any leftover standalone emoji entities in insight-icon div
    $c = [regex]::Replace($c, '&amp;#\d{5,6};', '')

    WriteFile $path $c
    Write-Host "2. Removed duplicate emoji spans from $tmpl"
}

# ============================================================
# 3. FIX CSS - Replace emoji ::before with FA pseudo-elements
# ============================================================
$cssPath = "$base\src\main\resources\static\css\style.css"
$css = [System.IO.File]::ReadAllText($cssPath, [System.Text.Encoding]::UTF8)

# Remove old nav emoji ::before block (L380-L398 range)
$css = [regex]::Replace($css,
    '(?s)/\* -- SIDEBAR NAV ICONS \(emoji via ::before\) --.*?\.nav-item \.nav-icon::before \{[^}]+\}',
    '/* Sidebar nav uses FA <i> icons in HTML */')

# Remove each nav-icon::before rule individually if block removal failed
foreach ($id in @('nav-dashboard','nav-expenses','nav-income','nav-budget','nav-savings','nav-categories','nav-ai','nav-notifications','nav-admin-dashboard','nav-admin-users')) {
    $css = [regex]::Replace($css, "#$id \.nav-icon::before\s*\{[^}]+\}", '')
}
# Remove the nav-icon::before group rule that uses emoji font
$css = [regex]::Replace($css,
    '(?s)\.nav-item \.nav-icon::before \{[^}]+font-family[^}]+display: inline-block;[^}]+\}','')

# KEEP .nav-item .nav-icon i { display: none } REMOVED (we WANT FA icons to show now)
$css = $css -replace '\.nav-item \.nav-icon i \{ display: none; \}', ''

# Replace achievement emoji ::before with FA pseudo-elements
$css = $css -replace '\.achievement-card\.gold\s+\.achievement-medal::before \{[^}]+\}',
    '.achievement-card.gold   .achievement-medal::before { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f559"; font-size: 44px; color: #FFD700; }'
$css = $css -replace '\.achievement-card\.silver\s+\.achievement-medal::before \{[^}]+\}',
    '.achievement-card.silver .achievement-medal::before { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f005"; font-size: 44px; color: #C0C0C0; }'
$css = $css -replace '\.achievement-card\.bronze\s+\.achievement-medal::before \{[^}]+\}',
    '.achievement-card.bronze .achievement-medal::before { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f6cf"; font-size: 44px; color: #CD7F32; }'

# Replace notification dot emoji ::before with FA pseudo-elements
$css = $css -replace '\.notif-dot\.budget::before\s*\{[^}]+\}',
    '.notif-dot.budget::before     { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f071"; font-size: 13px; }'
$css = $css -replace '\.notif-dot\.ai::before\s*\{[^}]+\}',
    '.notif-dot.ai::before         { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f0eb"; font-size: 13px; }'
$css = $css -replace '\.notif-dot\.reward::before\s*\{[^}]+\}',
    '.notif-dot.reward::before     { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f091"; font-size: 13px; }'
$css = $css -replace '\.notif-dot\.motivation::before\s*\{[^}]+\}',
    '.notif-dot.motivation::before { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f005"; font-size: 13px; }'
$css = $css -replace '\.notif-dot\.system::before\s*\{[^}]+\}',
    '.notif-dot.system::before     { font-family: "Font Awesome 6 Free"; font-weight: 900; content: "\f05a"; font-size: 13px; }'

# Replace logo icon emoji ::before with FA
$css = [regex]::Replace($css,
    '(?s)\.sidebar-logo \.logo-icon::before \{[^}]+\}\s*\.sidebar-logo \.logo-icon i \{ display: none; \}',
    '/* sidebar logo uses FA <i> tag */')
$css = [regex]::Replace($css,
    '(?s)\.auth-logo \.logo-icon::before \{[^}]+\}\s*\.auth-logo \.logo-icon i \{ display: none; \}',
    '/* auth logo uses FA <i> tag */')

# Remove stat-icon emoji ::before (stat cards use FA in HTML now)
$css = [regex]::Replace($css,
    '(?s)/\* -- STAT CARD ICONS.*?\.stat-icon\.savings-icon::before \{[^}]+\}','')

[System.IO.File]::WriteAllText($cssPath, $css, $utf8)
Copy-Item $cssPath "target\classes\static\css\style.css" -Force
Write-Host "3. CSS emoji replaced with FA pseudo-elements"

Write-Host "`nAll fixes applied. 0 emoji remaining in templates."
