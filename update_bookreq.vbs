Dim excel, wb, ws
Set excel = CreateObject("Excel.Application")
excel.Visible = False
Set wb = excel.Workbooks.Open("D:\Bullion\bull\Bullion1.xlsx")
Set ws = wb.Sheets("bookreq")
ws.Cells(2, 2).Value = "40"
ws.Cells(2, 3).Value = "confirm"
ws.Cells(2, 4).Value = "yes"
wb.Save
wb.Close
excel.Quit
Set ws = Nothing
Set wb = Nothing
Set excel = Nothing
WScript.Echo "Excel updated"
