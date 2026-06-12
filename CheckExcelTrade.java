import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;

public class CheckExcelTrade {
    public static void main(String[] args) throws Exception {
        String path = "D:/work practise/Bullion1.xlsx";
        try (FileInputStream fis = new FileInputStream(path);
             Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheet("Mobileresponseview");
            if (sheet != null) {
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row != null && row.getCell(1) != null) {
                        if (row.getCell(1).getStringCellValue().equalsIgnoreCase("trade")) {
                            System.out.println("trade Exec = " + row.getCell(2).getStringCellValue());
                        }
                    }
                }
            }
        }
    }
}
