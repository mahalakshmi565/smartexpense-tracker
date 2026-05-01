$w1252 = [System.Text.Encoding]::GetEncoding(1252)
$templates = Get-ChildItem "src\main\resources\templates" -Recurse -Filter "*.html"
$count = 0

foreach ($f in $templates) {
    $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
    # Read as W-1252 (lossless 1:1 byte->char mapping for all 256 values)
    $c = $w1252.GetString($bytes)

    # Replace Rs. (rupee: UTF-8 E2 82 B9 appears as 3 W-1252 chars)
    # â = 0xE2, ‚ = 0x82, ¹ = 0xB9
    $c = $c.Replace([string][char]0xE2 + [string][char]0x82 + [string][char]0xB9, "Rs.")

    # Replace hamburger menu ☰ (UTF-8 E2 98 B0 = 0xE2 0x98 0xB0)
    # â = 0xE2, ˜ = 0x98, ° = 0xB0
    $c = $c.Replace([string][char]0xE2 + [string][char]0x98 + [string][char]0xB0, "&#9776;")

    # Replace × close button (UTF-8 C3 97 = 0xC3 0x97)
    $c = $c.Replace([string][char]0xC3 + [string][char]0x97, "X")

    # Replace non-breaking space Â (0xC2 0xA0 in UTF-8 = C2 A0)
    $c = $c.Replace([string][char]0xC2 + [string][char]0xA0, " ")
    $c = $c.Replace([string][char]0xC2, "")

    # Remove ALL remaining non-ASCII characters (every emoji/corrupted pattern)
    $clean = New-Object System.Text.StringBuilder
    foreach ($ch in $c.ToCharArray()) {
        $code = [int]$ch
        if ($code -lt 0x80) {
            $null = $clean.Append($ch)
        }
    }
    $result = $clean.ToString()

    # Write back as pure UTF-8 (no BOM)
    $outBytes = [System.Text.Encoding]::UTF8.GetBytes($result)
    [System.IO.File]::WriteAllBytes($f.FullName, $outBytes)
    $count++
}
Write-Host "Cleaned $count templates"

# Verify
$bad = Get-ChildItem "src\main\resources\templates" -Recurse -Filter "*.html" | Where-Object {
    $content = [System.IO.File]::ReadAllText($_.FullName, [System.Text.Encoding]::UTF8)
    $content -match "[^\x00-\x7F]"
}
if ($bad) {
    Write-Host "Still has non-ASCII:"
    $bad | ForEach-Object { Write-Host "  $($_.Name)" }
} else {
    Write-Host "ALL CLEAN - Zero non-ASCII in templates"
}
