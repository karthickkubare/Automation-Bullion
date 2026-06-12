import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
public class ReadXlsx {
    public static void main(String[] args) throws Exception {
        String[] files = {
            "D:/work practise/trade/Scenario/BullionRegressionCases_Source.xlsx",
            "D:/work practise/Bullion1.xlsx"
        };
        for (String path : files) {
            System.out.println("\n========== FILE: " + path + " ==========");
            try (FileInputStream fis = new FileInputStream(path);
                 Workbook wb = new XSSFWorkbook(fis)) {
                DataFormatter fmt = new DataFormatter();
                System.out.println("Total sheets: " + wb.getNumberOfSheets());
                for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                    Sheet sheet = wb.getSheetAt(s);
                    int rows = sheet.getLastRowNum();
                    if (rows <= 0) continue;
                    System.out.println("\n--- SHEET [" + s + "]: " + sheet.getSheetName() + " | Rows: " + rows + " ---");
                    for (int r = 0; r <= Math.min(rows, 50); r++) {
                        Row row = sheet.getRow(r);
                        if (row == null) continue;
                        StringBuilder sb = new StringBuilder("R" + r + ": ");
                        boolean hasData = false;
                        for (int c = 0; c < row.getLastCellNum(); c++) {
                            String v = fmt.formatCellValue(row.getCell(c)).trim();
                            sb.append("[").append(v).append("]");
                            if (!v.isEmpty()) hasData = true;
                        }
                        if (hasData) System.out.println(sb);
                    }
                }
            }
        }
    }
}
