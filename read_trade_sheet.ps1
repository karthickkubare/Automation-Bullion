$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\Bullion\bull\Bullion1.xlsx')
$ws = $wb.Sheets.Item('trade')
$usedRange = $ws.UsedRange
$rowCount = $usedRange.Rows.Count

for ($r = 1; $r -le [Math]::Min($rowCount, 10); $r++) {
    $line = ""
    for ($c = 1; $c -le 15; $c++) {
        $val = $ws.Cells.Item($r, $c).Text
        $line += "$val | "
    }
    Write-Host "Row $r : $line"
}
$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
