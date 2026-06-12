$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\Bullion\bull\Bullion1.xlsx')
$ws = $wb.Sheets.Item('login')
for ($r = 1; $r -le 2; $r++) {
    $line = ""
    for ($c = 1; $c -le 3; $c++) {
        $line += $ws.Cells.Item($r, $c).Text + " | "
    }
    Write-Host $line
}
$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
