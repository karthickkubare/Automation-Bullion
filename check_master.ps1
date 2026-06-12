$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\trade\Bullion1.xlsx')

Write-Host "=== Master Sheet ==="
$ws = $wb.Sheets.Item('Master')
$usedRange = $ws.UsedRange
$rowCount = $usedRange.Rows.Count
$colCount = $usedRange.Columns.Count

for ($r = 1; $r -le $rowCount; $r++) {
    $func = ""
    $exec = ""
    Try { $func = $ws.Cells.Item($r, 2).Text } Catch {}
    Try { $exec = $ws.Cells.Item($r, 3).Text } Catch {}
    Write-Host "Row $r : Function=$func | Execute=$exec"
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
