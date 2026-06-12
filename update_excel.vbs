Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\trade\Bullion1.xlsx")
Set objMaster = objWorkbook.Sheets("Master")
lastRow = objMaster.UsedRange.Rows.Count
exists = False
For i = 2 To lastRow
    If LCase(objMaster.Cells(i, 2).Value) = "admininfo" Then
        exists = True
        objMaster.Cells(i, 3).Value = "yes"
    End If
Next
If Not exists Then
    row = lastRow + 1
    objMaster.Cells(row, 1).Value = row - 1
    objMaster.Cells(row, 2).Value = "admininfo"
    objMaster.Cells(row, 3).Value = "yes"
End If

' Ensure admininfo sheet exists
adminExists = False
For Each s In objWorkbook.Sheets
    If LCase(s.Name) = "admininfo" Then adminExists = True
Next
If Not adminExists Then
    Set s = objWorkbook.Sheets.Add
    s.Name = "admininfo"
    s.Cells(1, 1).Value = "S.No"
    s.Cells(1, 2).Value = "Text"
    s.Cells(1, 3).Value = "Active"
    s.Cells(1, 4).Value = "Execute"
    s.Cells(1, 5).Value = "Add"
    s.Cells(1, 6).Value = "Edit"
    s.Cells(1, 7).Value = "Edit Text"
    s.Cells(1, 8).Value = "Delete"
    
    s.Cells(2, 1).Value = 1
    s.Cells(2, 2).Value = "Admin Automation Test"
    s.Cells(2, 3).Value = "yes"
    s.Cells(2, 4).Value = "yes"
    s.Cells(2, 5).Value = "yes"
    s.Cells(2, 6).Value = "no"
    s.Cells(2, 7).Value = "Edited Text"
    s.Cells(2, 8).Value = "no"
End If

objWorkbook.Save
objWorkbook.Close
objExcel.Quit
