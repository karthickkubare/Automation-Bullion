$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\trade\Bullion1.xlsx')
$ws = $wb.Sheets.Item('newsevents')

$lastRow = $ws.UsedRange.Rows.Count
$lastCol = $ws.UsedRange.Columns.Count

Write-Host "=== newsevents Content (Row 2 to $lastRow) ==="
for ($r = 2; $r -le $lastRow; $r++) {
    $rowText = ""
    for ($c = 1; $c -le 15; $c++) {
        $val = $ws.Cells.Item($r, $c).Text
        $rowText = $rowText + "C" + $c + ": [" + $val + "] | "
    }
    Write-Host $rowText
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
