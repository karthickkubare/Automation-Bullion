$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\Bullion1.xlsx')

Write-Host "=== commoditygrp Sheet ==="
$ws = $wb.Sheets.Item('commoditygrp')
$usedRange = $ws.UsedRange
$rowCount = $usedRange.Rows.Count
$colCount = $usedRange.Columns.Count
Write-Host "Rows: $rowCount, Cols: $colCount"

for ($r = 1; $r -le [Math]::Min($rowCount, 15); $r++) {
    $line = ""
    for ($c = 1; $c -le $colCount; $c++) {
        $val = $ws.Cells.Item($r, $c).Text
        $line += "Col$c=$val | "
    }
    Write-Host "Row $r : $line"
}

Write-Host ""
Write-Host "=== Login Sheet ==="
$ls = $wb.Sheets.Item('login')
$usedRange2 = $ls.UsedRange
$rowCount2 = $usedRange2.Rows.Count
$colCount2 = $usedRange2.Columns.Count
for ($r = 1; $r -le [Math]::Min($rowCount2, 5); $r++) {
    $line = ""
    for ($c = 1; $c -le $colCount2; $c++) {
        $val = $ls.Cells.Item($r, $c).Text
        $line += "Col$c=$val | "
    }
    Write-Host "Row $r : $line"
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
