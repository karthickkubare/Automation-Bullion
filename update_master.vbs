Dim xlApp, wb, ws, i, func
Dim keepYes(9)
keepYes(0) = "Login"
keepYes(1) = "RcommodityType"
keepYes(2) = "commoditymaster"
keepYes(3) = "commoditygrp"
keepYes(4) = "adminuser"
keepYes(5) = "rpanelset"
keepYes(6) = "Marquee"
keepYes(7) = "newsevents"
keepYes(8) = "Popup"
keepYes(9) = "admininfo"

Set xlApp = CreateObject("Excel.Application")
xlApp.Visible = False
xlApp.DisplayAlerts = False
Set wb = xlApp.Workbooks.Open("D:\work practise\Bullion1.xlsx")
Set ws = wb.Sheets("Master")
Dim lastRow : lastRow = ws.UsedRange.Rows.Count

For i = 2 To lastRow
    func = Trim(ws.Cells(i, 2).Value)
    Dim found : found = False
    Dim j
    For j = 0 To 9
        If LCase(keepYes(j)) = LCase(func) Then found = True : Exit For
    Next
    If found Then
        ws.Cells(i, 3).Value = "yes"
    Else
        ws.Cells(i, 3).Value = "no"
    End If
Next
wb.Save()
wb.Close()
xlApp.Quit()
