Dim xlApp, wb, ws, i, func, exec
Set xlApp = CreateObject("Excel.Application")
xlApp.Visible = False
xlApp.DisplayAlerts = False
Set wb = xlApp.Workbooks.Open("D:\work practise\Bullion1.xlsx")
Set ws = wb.Sheets("Master")
Dim lastRow : lastRow = ws.UsedRange.Rows.Count
For i = 2 To lastRow
    func = Trim(ws.Cells(i, 2).Value)
    exec = Trim(ws.Cells(i, 3).Value)
    WScript.Echo func & " => " & exec
Next
wb.Close(False)
xlApp.Quit()
