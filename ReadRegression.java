import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
public class ReadRegression {
    public static void main(String[] args) throws Exception {
        String path = "D:/work practise/trade/Scenario/BullionRegressionCases_Source.xlsx";
        System.out.println("========== REGRESSION CASES ==========");
        try (FileInputStream fis = new FileInputStream(path);
             Workbook wb = new XSSFWorkbook(fis)) {
            DataFormatter fmt = new DataFormatter();
            System.out.println("Total sheets: " + wb.getNumberOfSheets());
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                Sheet sheet = wb.getSheetAt(s);
                int rows = sheet.getLastRowNum();
                System.out.println("\n=== SHEET["+s+"]: " + sheet.getSheetName() + " | Rows: " + rows + " ===");
                for (int r = 0; r <= Math.min(rows, 100); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    StringBuilder sb = new StringBuilder("R"+r+": ");
                    boolean hasData = false;
                    for (int c = 0; c < row.getLastCellNum(); c++) {
                        String v = fmt.formatCellValue(row.getCell(c)).trim();
                        if (!v.isEmpty()) { sb.append("[").append(v).append("] "); hasData = true; }
                    }
                    if (hasData) System.out.println(sb);
                }
            }
        }
    }
}
