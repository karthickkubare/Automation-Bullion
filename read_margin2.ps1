Stop-Process -Name EXCEL -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 3

$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$excel.DisplayAlerts = $false
Start-Sleep -Seconds 1

$wb = $excel.Workbooks.Open('D:\work practise\Bullion1.xlsx')
Start-Sleep -Seconds 1

if ($wb -eq $null) {
    Write-Host "ERROR: Could not open workbook"
    $excel.Quit()
    exit
}

Write-Host "=== All Sheet Names ==="
$count = $wb.Sheets.Count
for ($i = 1; $i -le $count; $i++) {
    Write-Host "  - $($wb.Sheets.Item($i).Name)"
}

Write-Host ""

# Try cusmargin
$found = $false
for ($i = 1; $i -le $count; $i++) {
    if ($wb.Sheets.Item($i).Name -eq 'cusmargin') {
        $found = $true
        $ws = $wb.Sheets.Item($i)
        $rowCount = $ws.UsedRange.Rows.Count
        $colCount = $ws.UsedRange.Columns.Count
        Write-Host "=== cusmargin Sheet (Rows=$rowCount, Cols=$colCount) ==="
        for ($r = 1; $r -le [Math]::Min($rowCount, 10); $r++) {
            $line = ""
            for ($c = 1; $c -le [Math]::Min($colCount, 8); $c++) {
                $val = $ws.Cells.Item($r, $c).Text
                $line += "Col$c=$val | "
            }
            Write-Host "Row $r : $line"
        }
        break
    }
}
if (-not $found) {
    Write-Host "cusmargin sheet NOT FOUND"
}

Write-Host ""
Write-Host "=== Master Sheet ==="
$ms = $wb.Sheets.Item('Master')
$rowCount = $ms.UsedRange.Rows.Count
for ($r = 1; $r -le $rowCount; $r++) {
    $func = $ms.Cells.Item($r, 2).Text
    $exec = $ms.Cells.Item($r, 3).Text
    Write-Host "Row $r : Function=$func | Execute=$exec"
}

$wb.Close($false)
Start-Sleep -Seconds 1
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
