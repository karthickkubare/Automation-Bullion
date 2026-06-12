import org.apache.poi.ss.usermodel.*;
import java.io.*;

public class ReadCredentials {
    public static void main(String[] args) throws Exception {
        Workbook wb = WorkbookFactory.create(new File("D:/work practise/Bullion1.xlsx"));
        DataFormatter fmt = new DataFormatter();
        
        System.out.println("=== LOGIN SHEET ===");
        Sheet login = wb.getSheet("login");
        if (login != null) {
            for (int i = 1; i <= login.getLastRowNum(); i++) {
                Row r = login.getRow(i);
                if (r != null && r.getCell(0) != null && !fmt.formatCellValue(r.getCell(0)).isEmpty()) {
                    System.out.println("Row " + i 
                        + " | URL: " + fmt.formatCellValue(r.getCell(0))
                        + " | User: " + fmt.formatCellValue(r.getCell(1))
                        + " | Pass: " + fmt.formatCellValue(r.getCell(2)));
                }
            }
        }
        wb.close();
    }
}
