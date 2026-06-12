Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\Bullion1.xlsx")

For Each sh In objWorkbook.Sheets
    WScript.Echo "========================================"
    WScript.Echo "SHEET: " & sh.Name
    WScript.Echo "========================================"
    
    Dim lastRow, lastCol
    lastRow = sh.UsedRange.Rows.Count
    lastCol = sh.UsedRange.Columns.Count
    
    For r = 1 To lastRow
        Dim rowStr
        rowStr = "Row " & r & ": "
        For c = 1 To lastCol
            Dim cv
            cv = sh.Cells(r, c).Value
            If IsNull(cv) Or IsEmpty(cv) Then cv = ""
            rowStr = rowStr & "[" & cv & "] "
        Next
        WScript.Echo rowStr
    Next
    WScript.Echo ""
Next

objWorkbook.Close False
objExcel.Quit
