Dim oExcel, oWB, oSheet, i
Set oExcel = CreateObject("Excel.Application")
oExcel.Visible = False
Set oWB = oExcel.Workbooks.Open("D:\work practise\Bullion1.xlsx")

Set oSheet = oWB.Sheets("Master")

' Disable all first
For i = 2 To 50
    If oSheet.Cells(i, 2).Value <> "" Then
        oSheet.Cells(i, 3).Value = "no"
    End If
Next

' Enable specific modules for WF-2
Dim modulesToEnable
modulesToEnable = Array("login", "rcommoditytype", "rpanel", "rpanelset", "commoditymaster", "commoditygrp", "premium", "trader", "customergrp", "userlogin", "trade", "limitorder", "bookreq", "pendingorder")

Dim modName, m
For i = 2 To 50
    modName = LCase(oSheet.Cells(i, 2).Value)
    For Each m In modulesToEnable
        If modName = m Then
            oSheet.Cells(i, 3).Value = "yes"
        End If
    Next
Next

oWB.Save
oWB.Close True
oExcel.Quit
