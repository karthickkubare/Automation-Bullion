Dim xlApp, wb, ws
Set xlApp = CreateObject("Excel.Application")
xlApp.Visible = False
xlApp.DisplayAlerts = False
Set wb = xlApp.Workbooks.Open("D:\work practise\Bullion2.xlsx")
WScript.Echo "=== SHEETS ==="
For Each ws In wb.Sheets
    WScript.Echo ws.Name
Next
wb.Close(False)
xlApp.Quit()
