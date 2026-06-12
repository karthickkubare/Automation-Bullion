$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\Bullion\bull\Bullion1.xlsx')
$ws = $wb.Sheets.Item('bookreq')
$usedRange = $ws.UsedRange
$rowCount = $usedRange.Rows.Count
$colCount = $usedRange.Columns.Count
Write-Host "Rows: $rowCount, Cols: $colCount"

for ($r = 1; $r -le $rowCount; $r++) {
    $line = ""
    for ($c = 1; $c -le $colCount; $c++) {
        $val = $ws.Cells.Item($r, $c).Text
        $line += "$val | "
    }
    Write-Host "Row $r : $line"
}
$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
