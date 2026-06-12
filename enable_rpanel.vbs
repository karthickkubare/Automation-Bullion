Dim oExcel, oWB, oSheet, i, r
Set oExcel = CreateObject("Excel.Application")
oExcel.Visible = False
Set oWB = oExcel.Workbooks.Open("D:\work practise\Bullion1.xlsx")

Set oSheet = oWB.Sheets("Master")

' Look for an empty row to add rpanel, or just overwrite rpanelset
For i = 1 To 50
    If LCase(oSheet.Cells(i, 2).Value) = "rpanelset" Then
        oSheet.Cells(i, 2).Value = "rpanel" ' Change name to rpanel
        oSheet.Cells(i, 3).Value = "yes"
    End If
    If LCase(oSheet.Cells(i, 2).Value) = "login" Then
        oSheet.Cells(i, 3).Value = "yes"
    End If
Next

oWB.Save
oWB.Close True
oExcel.Quit
