Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\trade\Bullion1.xlsx")

' List all sheets
WScript.Echo "=== ALL SHEETS IN WORKBOOK ==="
For Each sh In objWorkbook.Sheets
    WScript.Echo sh.Name
Next

objWorkbook.Close False
objExcel.Quit
