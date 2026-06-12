import java.io.FileInputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class DumpExcel {
    public static void main(String[] args) {
        String path = "d:/work practise/trade/Scenario/BullionRegressionCases_Source.xlsx";
        try (FileInputStream fis = new FileInputStream(path);
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            for (int s = 0; s < workbook.getNumberOfSheets(); s++) {
                Sheet sheet = workbook.getSheetAt(s);
                System.out.println("=== SHEET: " + sheet.getSheetName() + " ===");
                for (int r = 0; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    StringBuilder sb = new StringBuilder("Row " + r + ": ");
                    for (int c = 0; c < row.getLastCellNum(); c++) {
                        Cell cell = row.getCell(c);
                        if (cell == null) {
                            sb.append("[EMPTY]\t");
                        } else {
                            sb.append("[").append(new DataFormatter().formatCellValue(cell)).append("]\t");
                        }
                    }
                    System.out.println(sb.toString());
                }
                System.out.println();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
