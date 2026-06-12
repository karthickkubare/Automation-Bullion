$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\trade\Bullion1.xlsx')

Write-Host "=== Customergrp Sheet ==="
$ws = $wb.Sheets.Item('Customergrp')
$usedRange = $ws.UsedRange
$rowCount = $usedRange.Rows.Count

for ($r = 1; $r -le 10; $r++) {
    $c1 = ""
    $c2 = ""
    $c3 = ""
    Try { $c1 = $ws.Cells.Item($r, 2).Text } Catch {}
    Try { $c2 = $ws.Cells.Item($r, 3).Text } Catch {}
    Try { $c3 = $ws.Cells.Item($r, 4).Text } Catch {}
    Write-Host "Row $r : Cust=$c1 | Grp=$c2 | Exec=$c3"
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
