$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\trade\Bullion1.xlsx')

Write-Host "=== All Sheet Names ==="
foreach ($sheet in $wb.Sheets) {
    Write-Host $sheet.Name
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
