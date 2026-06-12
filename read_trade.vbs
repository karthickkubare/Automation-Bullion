Dim oExcel, oWB, oSheet, r, c, lastRow, lastCol, line
Set oExcel = CreateObject("Excel.Application")
oExcel.Visible = False
Set oWB = oExcel.Workbooks.Open("D:\work practise\Bullion1.xlsx")

' Find the trade sheet
Dim sheetName
sheetName = ""
Dim i
For i = 1 To oWB.Sheets.Count
    If LCase(oWB.Sheets(i).Name) = "trade" Then
        sheetName = oWB.Sheets(i).Name
    End If
Next

If sheetName = "" Then
    WScript.Echo "ERROR: No sheet named 'trade' found."
    WScript.Echo "Available sheets:"
    For i = 1 To oWB.Sheets.Count
        WScript.Echo "  - " & oWB.Sheets(i).Name
    Next
Else
    Set oSheet = oWB.Sheets(sheetName)
    lastRow = oSheet.UsedRange.Rows.Count
    lastCol = oSheet.UsedRange.Columns.Count
    WScript.Echo "Sheet: " & sheetName & " | Rows: " & lastRow & " | Cols: " & lastCol
    WScript.Echo "---"
    For r = 1 To lastRow
        line = "Row " & r & ": "
        For c = 1 To lastCol
            line = line & "[" & c-1 & "]=" & oSheet.Cells(r,c).Value & "  "
        Next
        WScript.Echo line
    Next
End If

oWB.Close False
oExcel.Quit
