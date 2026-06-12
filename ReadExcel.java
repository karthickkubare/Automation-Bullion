import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;

public class ReadExcel {
    public static void main(String[] args) throws Exception {
        FileInputStream fis = new FileInputStream("Bullion1.xlsx");
        Workbook wb = new XSSFWorkbook(fis);
        Sheet sheet = wb.getSheet("newsevents");
        if (sheet == null) {
            System.out.println("Sheet newsevents not found!");
            return;
        }
        DataFormatter df = new DataFormatter();
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            System.out.print("Row " + i + ": ");
            for (int j = 0; j < 15; j++) {
                Cell cell = row.getCell(j);
                System.out.print("[" + j + ": " + df.formatCellValue(cell) + "] ");
            }
            System.out.println();
        }
        wb.close();
        fis.close();
    }
}
