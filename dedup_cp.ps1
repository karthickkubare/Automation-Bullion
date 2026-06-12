$cp_raw = (Get-Content "d:\work practise\trade\run.cp" -Raw).Trim()
$cp_parts = $cp_raw -split ";"
$final_items = @{}

foreach ($part in $cp_parts) {
    if (-not $part.Trim()) { continue }
    $basename = [System.IO.Path]::GetFileNameWithoutExtension($part)
    # Basic deduplication: if filename contains a version, try to keep latest
    # But for simplicity, I'll just keep the first one I find unless it's a known conflict
    if ($basename -match "commons-io") {
        # Force 2.20.0
        $final_items["commons-io"] = "C:\Users\Logimax\.m2\repository\commons-io\commons-io\2.20.0\commons-io-2.20.0.jar"
        continue
    }
    if ($basename -match "poi") {
        if ($basename -match "ooxml") {
             $final_items["poi-ooxml"] = "C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml\5.3.0\poi-ooxml-5.3.0.jar"
        } else {
             $final_items["poi"] = "C:\Users\Logimax\.m2\repository\org\apache\poi\poi\5.4.1\poi-5.4.1.jar"
        }
        continue
    }
    if ($basename -match "selenium-api") {
        $final_items["selenium-api"] = "C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-api\4.25.0\selenium-api-4.25.0.jar"
        continue
    }
    # Add others normally
    if (-not $final_items.ContainsKey($basename)) {
        $final_items[$basename] = $part
    }
}

$cp_string = ($final_items.Values | Where-Object { $_ } | Get-Unique) -join ";"
# Add necessary dirs
if ($cp_string -notmatch "target\\classes") { $cp_string += ";target\classes" }
if ($cp_string -notmatch "src\\main\\resources") { $cp_string += ";src\main\resources" }

$cp_string | Out-File -FilePath "d:\work practise\trade\run_deduped.cp" -Encoding Ascii
Write-Host "Deduplicated CP written to run_deduped.cp"
