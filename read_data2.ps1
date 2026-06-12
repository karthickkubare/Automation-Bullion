$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open('D:\work practise\trade\Bullion1.xlsx')

Write-Host "=== Master Sheet ==="
$ws = $wb.Sheets.Item('Master')
$max = $ws.UsedRange.Rows.Count
for ($r = 1; $r -le $max; $r++) {
    $c2 = ""
    $c3 = ""
    Try { $c2 = $ws.Cells.Item($r, 2).Text; $c3 = $ws.Cells.Item($r, 3).Text } Catch {}
    Write-Host "Row $r : $c2 | $c3"
}

Write-Host "`n=== Customergrp Sheet ==="
Try {
    $ws2 = $wb.Sheets.Item('customergrp')
    $max2 = $ws2.UsedRange.Rows.Count
    for ($r = 1; $r -le $max2; $r++) {
        $rowStr = ""
        for ($c = 1; $c -le 4; $c++) {
            Try { $rowStr += $ws2.Cells.Item($r, $c).Text + ' | ' } Catch {}
        }
        Write-Host "Row $r : $rowStr"
    }
} Catch {
    Write-Host "Error reading Customergrp sheet: $_"
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.Interopservices.Marshal]::ReleaseComObject($excel) | Out-Null
