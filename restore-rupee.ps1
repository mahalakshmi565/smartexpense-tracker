$utf8 = [System.Text.Encoding]::UTF8
$r = [string][char]0x20B9   # ₹ built from Unicode codepoint - no encoding risk
$base = "src\main\resources\templates\user"

function Patch($file, $pairs) {
    $path = Join-Path $base $file
    if (-not (Test-Path $path)) { Write-Host "SKIP: $file"; return }
    $c = [System.IO.File]::ReadAllText($path, $utf8)
    $changed = $false
    foreach ($p in $pairs) { 
        if ($c.Contains($p[0])) { 
            $c = $c.Replace($p[0], $p[1])
            $changed = $true
        } 
    }
    if ($changed) {
        [System.IO.File]::WriteAllBytes($path, $utf8.GetBytes($c))
        Write-Host "Patched: $file"
    } else {
        Write-Host "No match: $file"
    }
}

# Build safe replacement strings using concatenation (avoids quoting issues)
$incomeOld   = '|' + '${#numbers.formatDecimal(totalIncome != null ? totalIncome : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$incomeNew   = '|' + $r + '${#numbers.formatDecimal(totalIncome != null ? totalIncome : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$expenseOld  = '|' + '${#numbers.formatDecimal(totalExpense != null ? totalExpense : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$expenseNew  = '|' + $r + '${#numbers.formatDecimal(totalExpense != null ? totalExpense : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$balanceOld  = '|' + '${#numbers.formatDecimal(netBalance != null ? netBalance : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$balanceNew  = '|' + $r + '${#numbers.formatDecimal(netBalance != null ? netBalance : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$savingsOld  = '|' + '${#numbers.formatDecimal(totalSavings != null ? totalSavings : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$savingsNew  = '|' + $r + '${#numbers.formatDecimal(totalSavings != null ? totalSavings : 0, 1, ' + "'COMMA', 0, 'POINT')}|"
$expAmtOld   = '|' + '${#numbers.formatDecimal(expense.amount,1,' + "'COMMA',2,'POINT')}|"
$expAmtNew   = '|' + $r + '${#numbers.formatDecimal(expense.amount,1,' + "'COMMA',2,'POINT')}|"
$chartOld    = "label: 'Expenses ()',"
$chartNew    = "label: 'Expenses (" + $r + ")',"

# ── dashboard.html ────────────────────────────────────────────────────────
Patch "dashboard.html" @(
    @($incomeOld,  $incomeNew),
    @($expenseOld, $expenseNew),
    @($balanceOld, $balanceNew),
    @($savingsOld, $savingsNew),
    @($expAmtOld,  $expAmtNew),
    @($chartOld,   $chartNew)
)

# ── ai-insights.html ──────────────────────────────────────────────────────
Patch "ai-insights.html" @(
    @($incomeOld,  $incomeNew),
    @($expenseOld, $expenseNew),
    @($balanceOld, $balanceNew)
)

# ── expenses.html / income.html / budget.html - broad Rs.-> rupee sweep ──
$others = @("expenses.html","income.html","budget.html","savings.html","subscription.html")
foreach ($name in $others) {
    $path = Join-Path $base $name
    if (-not (Test-Path $path)) { continue }
    $c = [System.IO.File]::ReadAllText($path, $utf8)
    $orig = $c
    # Replace |Rs. prefix (from pipe-delimited Thymeleaf expressions)
    $c = $c.Replace('|Rs.' , '|' + $r)
    # Replace any remaining Rs.$ patterns (leftover from nuclear cleanup)
    $c = $c.Replace('Rs.$', $r + '$')
    if ($c -ne $orig) {
        [System.IO.File]::WriteAllBytes($path, $utf8.GetBytes($c))
        Write-Host "Rs->Rupee: $name"
    }
}

Write-Host "`nRupee symbols fully restored!"
