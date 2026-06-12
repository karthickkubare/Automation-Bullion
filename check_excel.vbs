Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\trade\Bullion1.xlsx")
Set s = objWorkbook.Sheets("admininfo")
row = 2
WScript.Echo "Row " & row & ":"
For col = 1 To 8
    WScript.Echo "Col " & col & ": " & s.Cells(row, col).Value
Next
objWorkbook.Close
objExcel.Quit
