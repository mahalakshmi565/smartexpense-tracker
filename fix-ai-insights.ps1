
$utf8 = New-Object System.Text.UTF8Encoding($false)
$path  = Join-Path $PSScriptRoot "src\main\resources\templates\user\ai-insights.html"
$c     = [System.IO.File]::ReadAllText($path, [System.Text.Encoding]::UTF8)

# ─────────────────────────────────────────────────────────────────────────────
# The insight-icon div has a broken multi-line th:classappend.
# We replace the ENTIRE insight card section with a clean, working version.
# Strategy: locate the start tag of the first insight-card div and replace
# just the inner icon div's th:classappend attribute using a regex.
# ─────────────────────────────────────────────────────────────────────────────

# Fix: replace the broken <div class="insight-icon" th:classappend=...> block
# with a th:with + clean single-line version
$broken = @'
        <div class="insight-icon"
             th:classappend="${insight.insightType != null ? (
               insight.insightType.name() == 'ANOMALY'        ? ' anomaly'        : (
               insight.insightType.name() == 'PREDICTION'     ? ' prediction'     : (
               insight.insightType.name() == 'RECOMMENDATION' ? ' recommendation' : (
               insight.insightType.name() == 'BUDGET_WARNING' ? ' warning'        :
                                                                 ' pattern'))))} 
'@

$fixed = @'
        <div th:with="itype=${insight.insightType != null ? insight.insightType.name() : 'SPENDING_PATTERN'}"
             class="insight-icon"
             th:classappend="${itype == 'ANOMALY' ? ' anomaly' : (itype == 'PREDICTION' ? ' prediction' : (itype == 'RECOMMENDATION' ? ' recommendation' : (itype == 'BUDGET_WARNING' ? ' warning' : ' pattern')))}"
'@

if ($c.Contains($broken)) {
    $c = $c.Replace($broken, $fixed)
    Write-Host "SUCCESS: Fixed broken classappend on insight-icon div"
} else {
    Write-Host "Pattern not found literally - using regex approach"
    # Use regex to find and replace the broken section
    $pattern = '(?s)<div class="insight-icon"\s+th:classappend="\$\{insight\.insightType != null \? \([^}]+\}\s*"'
    $replacement = '<div th:with="itype=${insight.insightType != null ? insight.insightType.name() : ''SPENDING_PATTERN''}" class="insight-icon" th:classappend="${itype == ''ANOMALY'' ? '' anomaly'' : (itype == ''PREDICTION'' ? '' prediction'' : (itype == ''RECOMMENDATION'' ? '' recommendation'' : (itype == ''BUDGET_WARNING'' ? '' warning'' : '' pattern'')))}"'
    if ($c -match $pattern) {
        $c = [regex]::Replace($c, $pattern, $replacement)
        Write-Host "SUCCESS: Fixed via regex"
    } else {
        Write-Host "ERROR: Could not find the broken pattern"
        # Show what's around insight-icon
        $idx = $c.IndexOf('insight-icon"')
        if ($idx -ge 0) {
            Write-Host "Found at index $idx, context:"
            Write-Host $c.Substring([Math]::Max(0,$idx-10), [Math]::Min(600,$c.Length-$idx))
        }
    }
}

# Also fix the badge classappend (same nested ternary pattern)
$brokenBadge = @'
                  th:classappend="${insight.insightType != null ? (
                    insight.insightType.name() == 'ANOMALY'        ? ' badge-danger'  : (
                    insight.insightType.name() == 'PREDICTION'     ? ' badge-info'    : (
                    insight.insightType.name() == 'RECOMMENDATION' ? ' badge-success' :
                                                                     ' badge-warning'))) : ' badge-warning'}"
'@

$fixedBadge = @'
                  th:classappend="${insight.insightType != null and insight.insightType.name() == 'ANOMALY' ? ' badge-danger' : (insight.insightType != null and insight.insightType.name() == 'PREDICTION' ? ' badge-info' : (insight.insightType != null and insight.insightType.name() == 'RECOMMENDATION' ? ' badge-success' : ' badge-warning'))}"
'@

if ($c.Contains($brokenBadge)) {
    $c = $c.Replace($brokenBadge, $fixedBadge)
    Write-Host "SUCCESS: Fixed badge classappend"
} else {
    Write-Host "Badge pattern not matched (may already be correct)"
}

[System.IO.File]::WriteAllText($path, $c, $utf8)

# Verify no non-ASCII
$bytes = [System.IO.File]::ReadAllBytes($path)
$nonAscii = ($bytes | Where-Object { $_ -gt 127 }).Count
Write-Host "Non-ASCII bytes: $nonAscii  | File size: $($bytes.Length) bytes"
Write-Host "Done."
