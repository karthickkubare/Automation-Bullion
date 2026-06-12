$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\Bullion\bull\Bullion1.xlsx')
$ws = $wb.Sheets.Item('Master')
$rows = $ws.UsedRange.Rows.Count
for ($r = 1; $r -le $rows; $r++) {
    $line = ""
    for ($c = 1; $c -le 5; $c++) {
        $line += $ws.Cells.Item($r, $c).Text + " | "
    }
    Write-Host $line
}
$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
