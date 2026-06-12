Dim oExcel, oWB, oSheet, r, c, lastRow, lastCol, line
Set oExcel = CreateObject("Excel.Application")
oExcel.Visible = False
Set oWB = oExcel.Workbooks.Open("D:\work practise\Bullion1.xlsx")

Dim sheetName
sheetName = "rpanelset"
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

oWB.Close False
oExcel.Quit
