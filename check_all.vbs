Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\trade\Bullion1.xlsx")
Set s = objWorkbook.Sheets("admininfo")

WScript.Echo "Sheet admininfo:"
For r = 1 To 3
    WScript.Echo "Row " & r & ":"
    For c = 1 To 8
        WScript.Echo "  Col " & c & ": " & s.Cells(r, c).Value
    Next
Next
objWorkbook.Close
objExcel.Quit
