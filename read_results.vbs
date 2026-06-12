Dim xlApp, wb, ws, i
Set xlApp = CreateObject("Excel.Application")
xlApp.Visible = False
xlApp.DisplayAlerts = False
Set wb = xlApp.Workbooks.Open("D:\work practise\Bullion1.xlsx")
Set ws = wb.Sheets("Master")
Dim lastRow : lastRow = ws.UsedRange.Rows.Count
WScript.Echo "=== LAST RUN RESULTS ==="
For i = 2 To lastRow
    Dim func, exec, result
    func   = Trim(ws.Cells(i, 2).Value)
    exec   = Trim(ws.Cells(i, 3).Value)
    result = Trim(ws.Cells(i, 4).Value)
    WScript.Echo func & " | Execute: " & exec & " | Result: " & result
Next
wb.Close(False)
xlApp.Quit()
