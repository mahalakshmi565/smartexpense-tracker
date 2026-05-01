
param()
$utf8 = New-Object System.Text.UTF8Encoding($false)
$base  = "src\main\resources\templates\user"

# ═══════════════════════════════════════════════════════════════════════════════
# FIX 1 – DASHBOARD: empty insight-icon spans → Font Awesome i tags with th:with
# ═══════════════════════════════════════════════════════════════════════════════
$dashPath = Join-Path $PSScriptRoot "$base\dashboard.html"
$c = [System.IO.File]::ReadAllText($dashPath, [System.Text.Encoding]::UTF8)

# Old: <div class="insight-icon" th:classappend="..."><span th:text="..."></span></div>
# New: th:with + conditional <i> tags
$oldIconBlock = @'
<div class="insight-icon"
                   th:classappend="${insight.insightType.name() == 'ANOMALY' ? 'anomaly' : insight.insightType.name() == 'PREDICTION' ? 'prediction' : insight.insightType.name() == 'RECOMMENDATION' ? 'recommendation' : 'pattern'}"><span th:text="${insight.insightType.name() == 'ANOMALY' ? '' : insight.insightType.name() == 'PREDICTION' ? '' : insight.insightType.name() == 'RECOMMENDATION' ? '' : ''}"></span></div>
'@

$newIconBlock = @'
<div th:with="dtype=${insight.insightType != null ? insight.insightType.name() : 'SPENDING_PATTERN'}"
                   class="insight-icon"
                   th:classappend="${dtype == 'ANOMALY' ? ' anomaly' : (dtype == 'PREDICTION' ? ' prediction' : (dtype == 'RECOMMENDATION' ? ' recommendation' : (dtype == 'BUDGET_WARNING' ? ' warning' : ' pattern')))}">
                  <i class="fas fa-chart-bar"             th:if="${dtype == 'SPENDING_PATTERN'}"></i>
                  <i class="fas fa-triangle-exclamation"  th:if="${dtype == 'ANOMALY'}"></i>
                  <i class="fas fa-eye"                   th:if="${dtype == 'PREDICTION'}"></i>
                  <i class="fas fa-lightbulb"             th:if="${dtype == 'RECOMMENDATION'}"></i>
                  <i class="fas fa-bell"                  th:if="${dtype == 'BUDGET_WARNING'}"></i>
                  <i class="fas fa-chart-bar"             th:if="${dtype != 'SPENDING_PATTERN' and dtype != 'ANOMALY' and dtype != 'PREDICTION' and dtype != 'RECOMMENDATION' and dtype != 'BUDGET_WARNING'}"></i>
                </div>
'@

if ($c.Contains($oldIconBlock)) {
    $c = $c.Replace($oldIconBlock, $newIconBlock)
    Write-Host "dashboard.html: fixed insight icon block"
} else {
    # Broader regex replacement
    $pattern = '(?s)<div class="insight-icon"\s+th:classappend="[^"]+"><span th:text="[^"]+"></span></div>'
    if ($c -match $pattern) {
        $c = [regex]::Replace($c, $pattern, $newIconBlock.Trim())
        Write-Host "dashboard.html: fixed insight icon via regex"
    } else {
        Write-Host "dashboard.html: insight-icon pattern not matched - check manually"
        # Show current state
        $idx = $c.IndexOf('insight-icon"')
        if ($idx -ge 0) { Write-Host $c.Substring($idx, [Math]::Min(300, $c.Length-$idx)) }
    }
}

[System.IO.File]::WriteAllText($dashPath, $c, $utf8)

# ═══════════════════════════════════════════════════════════════════════════════
# FIX 2 – EXPENSES: empty edit button + empty delete link → add FA icons
# ═══════════════════════════════════════════════════════════════════════════════
$expPath = Join-Path $PSScriptRoot "$base\expenses.html"
$c = [System.IO.File]::ReadAllText($expPath, [System.Text.Encoding]::UTF8)

# Fix empty edit button
$c = $c -replace 'class="btn btn-outline btn-sm btn-icon edit-expense-btn"([^>]*)></button>',
                 'class="btn btn-outline btn-sm btn-icon edit-expense-btn"$1><i class="fas fa-pencil"></i></button>'

# Fix empty delete link
$c = $c -replace '(class="btn btn-danger btn-sm btn-icon"[^>]*onclick="return confirm\(''Delete this expense\?''\)"[^>]*)></a>',
                 '$1><i class="fas fa-trash"></i></a>'

# Also fix "Amount (Rs.)" label in modal
$c = $c -replace 'Amount \(Rs\.\)', 'Amount (&#8377;)'

[System.IO.File]::WriteAllText($expPath, $c, $utf8)
Write-Host "expenses.html: fixed edit/delete button icons"

# ═══════════════════════════════════════════════════════════════════════════════
# FIX 3 – INCOME: empty edit button + empty delete link → add FA icons
# ═══════════════════════════════════════════════════════════════════════════════
$incPath = Join-Path $PSScriptRoot "$base\income.html"
$c = [System.IO.File]::ReadAllText($incPath, [System.Text.Encoding]::UTF8)

$c = $c -replace 'class="btn btn-outline btn-sm btn-icon edit-income-btn"([^>]*)></button>',
                 'class="btn btn-outline btn-sm btn-icon edit-income-btn"$1><i class="fas fa-pencil"></i></button>'

$c = $c -replace '(class="btn btn-danger btn-sm btn-icon"[^>]*onclick="return confirm\(''Delete this income record\?''\)"[^>]*)></a>',
                 '$1><i class="fas fa-trash"></i></a>'

$c = $c -replace 'Amount \(Rs\.\)', 'Amount (&#8377;)'

[System.IO.File]::WriteAllText($incPath, $c, $utf8)
Write-Host "income.html: fixed edit/delete button icons"

# ═══════════════════════════════════════════════════════════════════════════════
# FIX 4 – BUDGET: empty delete link → add FA icon; also check edit
# ═══════════════════════════════════════════════════════════════════════════════
$budPath = Join-Path $PSScriptRoot "$base\budget.html"
$c = [System.IO.File]::ReadAllText($budPath, [System.Text.Encoding]::UTF8)

# Delete button
$c = $c -replace '(class="btn btn-danger btn-sm btn-icon"[^>]*onclick="return confirm\(''Delete this budget\?''\)"[^>]*)></a>',
                 '$1><i class="fas fa-trash"></i></a>'

# Edit button (if exists)
$c = $c -replace 'class="btn btn-outline btn-sm btn-icon edit-budget-btn"([^>]*)></button>',
                 'class="btn btn-outline btn-sm btn-icon edit-budget-btn"$1><i class="fas fa-pencil"></i></button>'

[System.IO.File]::WriteAllText($budPath, $c, $utf8)
Write-Host "budget.html: fixed delete button icon"

# ═══════════════════════════════════════════════════════════════════════════════
# FIX 5 – CATEGORIES: check and fix action buttons
# ═══════════════════════════════════════════════════════════════════════════════
$catPath = Join-Path $PSScriptRoot "$base\categories.html"
if (Test-Path $catPath) {
    $c = [System.IO.File]::ReadAllText($catPath, [System.Text.Encoding]::UTF8)
    $orig = $c
    $c = $c -replace 'class="btn btn-outline btn-sm btn-icon([^"]*)"([^>]*)></button>',
                     'class="btn btn-outline btn-sm btn-icon$1"$2><i class="fas fa-pencil"></i></button>'
    $c = $c -replace '(class="btn btn-danger btn-sm btn-icon"[^>]*onclick="return confirm\([^)]+\)"[^>]*)></a>',
                     '$1><i class="fas fa-trash"></i></a>'
    if ($c -ne $orig) {
        [System.IO.File]::WriteAllText($catPath, $c, $utf8)
        Write-Host "categories.html: fixed action button icons"
    } else {
        Write-Host "categories.html: no empty icon buttons found"
    }
}

# ═══════════════════════════════════════════════════════════════════════════════
# FIX 6 – MODAL CLOSE BUTTONS: empty modal close buttons → x icon
# ═══════════════════════════════════════════════════════════════════════════════
$files = @("expenses.html","income.html","budget.html","categories.html") | ForEach-Object { Join-Path $PSScriptRoot "$base\$_" }
foreach ($f in $files) {
    if (!(Test-Path $f)) { continue }
    $c = [System.IO.File]::ReadAllText($f, [System.Text.Encoding]::UTF8)
    $orig = $c
    # Empty modal close buttons
    $c = $c -replace 'class="modal-close"([^>]*)></button>', 'class="modal-close"$1><i class="fas fa-times"></i></button>'
    if ($c -ne $orig) {
        [System.IO.File]::WriteAllText($f, $c, $utf8)
        Write-Host "  Fixed modal-close in: $(Split-Path $f -Leaf)"
    }
}

# ═══════════════════════════════════════════════════════════════════════════════
# VERIFY: Check non-ASCII in modified files
# ═══════════════════════════════════════════════════════════════════════════════
Write-Host "`n=== Non-ASCII check ==="
@("dashboard.html","expenses.html","income.html","budget.html","categories.html") | ForEach-Object {
    $p = Join-Path $PSScriptRoot "$base\$_"
    if (Test-Path $p) {
        $b = [System.IO.File]::ReadAllBytes($p)
        $bad = ($b | Where-Object {$_ -gt 127}).Count
        Write-Host "  $_ : $bad non-ASCII bytes"
    }
}
Write-Host "All done."
