$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\Bullion1.xlsx')

Write-Host "=== All Sheet Names ==="
foreach ($sheet in $wb.Sheets) {
    Write-Host "  - $($sheet.Name)"
}

Write-Host ""

# Try to read cusmargin sheet
try {
    $ws = $wb.Sheets.Item('cusmargin')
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
} catch {
    Write-Host "cusmargin sheet NOT FOUND or error: $_"
}

Write-Host ""

# Also read Master sheet to check cusmargin entry
try {
    $ms = $wb.Sheets.Item('Master')
    $rowCount = $ms.UsedRange.Rows.Count
    Write-Host "=== Master Sheet ==="
    for ($r = 1; $r -le $rowCount; $r++) {
        $func = $ms.Cells.Item($r, 2).Text
        $exec = $ms.Cells.Item($r, 3).Text
        Write-Host "Row $r : Function=$func | Execute=$exec"
    }
} catch {
    Write-Host "Master sheet error: $_"
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
