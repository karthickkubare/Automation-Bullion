$excel = New-Object -ComObject Excel.Application
$excel.Visible = $false
$wb = $excel.Workbooks.Open("D:\Bullion\bull\Bullion1.xlsx")

foreach ($ws in $wb.Worksheets) {
    Write-Host "===== SHEET: $($ws.Name) ====="
    $usedRange = $ws.UsedRange
    $rows = $usedRange.Rows.Count
    $cols = $usedRange.Columns.Count
    Write-Host "Rows: $rows  Cols: $cols"
    
    for ($r = 1; $r -le $rows; $r++) {
        $line = ""
        for ($c = 1; $c -le $cols; $c++) {
            $cell = $ws.Cells.Item($r, $c)
            $val = $cell.Text
            $line += "$val | "
        }
        Write-Host "Row $r : $line"
    }
    Write-Host ""
}

$wb.Close($false)
$excel.Quit()
[System.Runtime.InteropServices.Marshal]::ReleaseComObject($excel) | Out-Null
