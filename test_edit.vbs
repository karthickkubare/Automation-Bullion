Set objExcel = CreateObject("Excel.Application")
Set objWorkbook = objExcel.Workbooks.Open("D:\work practise\trade\Bullion1.xlsx")
Set s = objWorkbook.Sheets("admininfo")

' Assuming Kishore is in row 2 (row 1 is header)
' Columns: 1:S.No, 2:Text, 3:Active, 4:Execute, 5:Add, 6:Edit, 7:Edit Text, 8:Delete
' Let's mark Edit as yes and provide a value.
s.Cells(2, 5).Value = "no" ' Disable Add to focus on Edit
s.Cells(2, 6).Value = "yes"
s.Cells(2, 7).Value = "Kishore Edited"
s.Cells(2, 8).Value = "no" ' Disable Delete to keep it for now

objWorkbook.Save
objWorkbook.Close
objExcel.Quit
