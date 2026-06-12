Dim xlApp, wb, ws, i, j
Set xlApp = CreateObject("Excel.Application")
xlApp.Visible = False
xlApp.DisplayAlerts = False
Set wb = xlApp.Workbooks.Open("D:\work practise\Bullion2.xlsx")
Set ws = wb.Sheets("RcommodityType")
Dim lastRow : lastRow = ws.UsedRange.Rows.Count
Dim lastCol : lastCol = ws.UsedRange.Columns.Count
WScript.Echo "=== RcommodityType SHEET (Rows: " & lastRow & ", Cols: " & lastCol & ") ==="
For i = 1 To lastRow
    Dim line : line = "Row " & i & ": "
    For j = 1 To 14
        line = line & "[C" & j & "=" & ws.Cells(i,j).Text & "] "
    Next
    WScript.Echo line
Next
wb.Close(False)
xlApp.Quit()
