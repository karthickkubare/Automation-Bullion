Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\Bullion1.xlsx")
Set s = objWorkbook.Sheets("admininfo")
s.Cells(2, 2).Value = "AutoTest_" & Minute(Now) & Second(Now)
s.Cells(2, 3).Value = "yes"
s.Cells(2, 4).Value = "yes"
s.Cells(2, 5).Value = "yes" ' Add = yes
s.Cells(2, 6).Value = "yes" ' Edit = yes
s.Cells(2, 7).Value = "Edited_" & Minute(Now) & Second(Now)
s.Cells(2, 8).Value = "yes" ' Delete = yes
objWorkbook.Save
objWorkbook.Close
objExcel.Quit
