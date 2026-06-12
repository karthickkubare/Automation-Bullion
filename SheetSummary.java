import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;
public class SheetSummary {
    public static void main(String[] args) throws Exception {
        String path = "D:/work practise/trade/Scenario/BullionRegressionCases_Source.xlsx";
        try (FileInputStream fis = new FileInputStream(path);
             Workbook wb = new XSSFWorkbook(fis)) {
            DataFormatter fmt = new DataFormatter();
            System.out.println("Total sheets: " + wb.getNumberOfSheets());
            int totalCases = 0, totalPass = 0, totalFail = 0;
            for (int s = 0; s < wb.getNumberOfSheets(); s++) {
                Sheet sheet = wb.getSheetAt(s);
                int rows = sheet.getLastRowNum();
                int cases = 0, pass = 0, fail = 0;
                for (int r = 1; r <= rows; r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;
                    String tc = fmt.formatCellValue(row.getCell(1)).trim();
                    String status = fmt.formatCellValue(row.getCell(2)).trim();
                    String prio = fmt.formatCellValue(row.getCell(4)).trim();
                    if (!tc.isEmpty() && !status.isEmpty() && (status.equals("Pass")||status.equals("Fail"))) {
                        cases++;
                        if (status.equals("Pass")) pass++;
                        else fail++;
                    }
                }
                if (cases > 0) {
                    System.out.printf("Sheet[%2d] %-35s | Cases: %3d | Pass: %3d | Fail: %2d%n",
                        s, sheet.getSheetName(), cases, pass, fail);
                    totalCases += cases; totalPass += pass; totalFail += fail;
                }
            }
            System.out.println("\nTOTAL  Cases: " + totalCases + " | Pass: " + totalPass + " | Fail: " + totalFail);
            System.out.printf("Overall Pass Rate: %.1f%%%n", (totalPass * 100.0 / totalCases));
        }
    }
}
