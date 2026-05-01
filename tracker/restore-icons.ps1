$base = "src\main\resources\templates"
$utf8 = [System.Text.Encoding]::UTF8

# ── Step 1: Add Font Awesome 6 CDN to ALL templates ──────────────────────
$allHtml = Get-ChildItem $base -Recurse -Filter "*.html"
foreach ($f in $allHtml) {
    $c = [System.IO.File]::ReadAllText($f.FullName, $utf8)
    if ($c -notmatch 'font-awesome') {
        $c = $c.Replace('</head>', '<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"/></head>')
        [System.IO.File]::WriteAllBytes($f.FullName, $utf8.GetBytes($c))
    }
}
Write-Host "Step 1 done: Font Awesome added to all templates"

# ── Step 2: Sidebar nav icons ─────────────────────────────────────────────
$sb = "$base\fragments\sidebar.html"
$c = [System.IO.File]::ReadAllText($sb, $utf8)
$c = $c.Replace('<div class="logo-icon"></div>',          '<div class="logo-icon"><i class="fas fa-chart-line"></i></div>')
$c = $c.Replace('id="nav-dashboard"><span class="nav-icon"></span>',    'id="nav-dashboard"><span class="nav-icon"><i class="fas fa-gauge-high"></i></span>')
$c = $c.Replace('id="nav-expenses"><span class="nav-icon"></span>',     'id="nav-expenses"><span class="nav-icon"><i class="fas fa-receipt"></i></span>')
$c = $c.Replace('id="nav-income"><span class="nav-icon"></span>',       'id="nav-income"><span class="nav-icon"><i class="fas fa-wallet"></i></span>')
$c = $c.Replace('id="nav-budget"><span class="nav-icon"></span>',       'id="nav-budget"><span class="nav-icon"><i class="fas fa-chart-pie"></i></span>')
$c = $c.Replace('id="nav-savings"><span class="nav-icon"></span>',      'id="nav-savings"><span class="nav-icon"><i class="fas fa-piggy-bank"></i></span>')
$c = $c.Replace('id="nav-categories"><span class="nav-icon"></span>',   'id="nav-categories"><span class="nav-icon"><i class="fas fa-tags"></i></span>')
$c = $c.Replace('id="nav-ai"><span class="nav-icon"></span>',           'id="nav-ai"><span class="nav-icon"><i class="fas fa-brain"></i></span>')
$c = $c.Replace('id="nav-notifications"><span class="nav-icon"></span>','id="nav-notifications"><span class="nav-icon"><i class="fas fa-bell"></i></span>')
$c = $c.Replace('id="nav-admin-dashboard"><span class="nav-icon"></span>','id="nav-admin-dashboard"><span class="nav-icon"><i class="fas fa-gauge-high"></i></span>')
$c = $c.Replace('id="nav-admin-users"><span class="nav-icon"></span>',  'id="nav-admin-users"><span class="nav-icon"><i class="fas fa-users"></i></span>')
[System.IO.File]::WriteAllBytes($sb, $utf8.GetBytes($c))
Write-Host "Step 2 done: Sidebar icons restored"

# ── Step 3: Stat card icons in ALL templates ─────────────────────────────
foreach ($f in $allHtml) {
    $c = [System.IO.File]::ReadAllText($f.FullName, $utf8)
    $orig = $c
    $c = $c.Replace('<div class="stat-icon income-icon"></div>',  '<div class="stat-icon income-icon"><i class="fas fa-arrow-trend-up"></i></div>')
    $c = $c.Replace('<div class="stat-icon expense-icon"></div>',  '<div class="stat-icon expense-icon"><i class="fas fa-arrow-trend-down"></i></div>')
    $c = $c.Replace('<div class="stat-icon balance-icon"></div>',  '<div class="stat-icon balance-icon"><i class="fas fa-scale-balanced"></i></div>')
    $c = $c.Replace('<div class="stat-icon savings-icon"></div>',  '<div class="stat-icon savings-icon"><i class="fas fa-piggy-bank"></i></div>')
    if ($c -ne $orig) {
        [System.IO.File]::WriteAllBytes($f.FullName, $utf8.GetBytes($c))
        Write-Host "  Stat icons: $($f.Name)"
    }
}
Write-Host "Step 3 done: Stat card icons restored"

# ── Step 4: Hamburger + header action buttons ─────────────────────────────
foreach ($f in $allHtml) {
    $c = [System.IO.File]::ReadAllText($f.FullName, $utf8)
    $orig = $c
    $c = $c.Replace('<button class="menu-toggle" onclick="toggleSidebar()"></button>',
                    '<button class="menu-toggle" onclick="toggleSidebar()"><i class="fas fa-bars"></i></button>')
    $c = $c.Replace('<a th:href="@{/ai-insights}" class="header-btn" id="header-ai" title="AI Insights"></a>',
                    '<a th:href="@{/ai-insights}" class="header-btn" id="header-ai" title="AI Insights"><i class="fas fa-brain"></i></a>')
    if ($c -ne $orig) {
        [System.IO.File]::WriteAllBytes($f.FullName, $utf8.GetBytes($c))
        Write-Host "  Buttons: $($f.Name)"
    }
}
Write-Host "Step 4 done: Hamburger + header buttons restored"

# ── Step 5: AI insights page special elements ─────────────────────────────
$ai = "$base\user\ai-insights.html"
$c = [System.IO.File]::ReadAllText($ai, $utf8)
$c = $c.Replace('<div style="font-size:48px;"></div>',
                '<div style="font-size:48px;color:var(--primary);"><i class="fas fa-robot"></i></div>')
$c = $c.Replace('id="generate-insights-btn"> Regenerate</button>',
                'id="generate-insights-btn"><i class="fas fa-rotate"></i> Regenerate</button>')
$c = $c.Replace('> Generate Now</button>',
                '><i class="fas fa-rotate"></i> Generate Now</button>')
[System.IO.File]::WriteAllBytes($ai, $utf8.GetBytes($c))
Write-Host "Step 5 done: AI Insights page special icons"

# ── Step 6: Fix header notification button (has trailing space + newline) ─
$dash = "$base\user\dashboard.html"
$c = [System.IO.File]::ReadAllText($dash, $utf8)
$c = $c.Replace(
    '<a th:href="@{/notifications}" class="header-btn" id="header-notif" title="Notifications"> ',
    '<a th:href="@{/notifications}" class="header-btn" id="header-notif" title="Notifications"><i class="fas fa-bell"></i>')
[System.IO.File]::WriteAllBytes($dash, $utf8.GetBytes($c))
Write-Host "Step 6 done: Dashboard notification button"

# ── Done ─────────────────────────────────────────────────────────────────
Write-Host "`nAll template icons restored with Font Awesome 6!"
