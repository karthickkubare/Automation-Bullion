Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\trade\Bullion1.xlsx")

' Read Master sheet
Set s = objWorkbook.Sheets("Master")
WScript.Echo "=== MASTER SHEET ==="
Dim lastRow, lastCol
lastRow = s.UsedRange.Rows.Count
lastCol = s.UsedRange.Columns.Count
WScript.Echo "Rows: " & lastRow & "  Cols: " & lastCol

For r = 1 To lastRow
    Dim rowData
    rowData = "Row " & r & ": "
    For c = 1 To lastCol
        Dim cellVal
        cellVal = s.Cells(r, c).Value
        If IsNull(cellVal) Or IsEmpty(cellVal) Then cellVal = ""
        rowData = rowData & "[" & cellVal & "] "
    Next
    WScript.Echo rowData
Next

objWorkbook.Close False
objExcel.Quit
