package Winbull.trade;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import Utils.PropertyUtil;

public class FixExcelAdmin {

    public static void main(String[] args) throws Exception {
        String path = PropertyUtil.getProperty("excelPath");
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = WorkbookFactory.create(fis);

        Sheet master = wb.getSheet("Master");
        if (master != null) {
            // Set Login = no (already logged in via userlogin)
            Row row1 = master.getRow(1);
            if (row1 != null) {
                row1.createCell(2).setCellValue("no");
            }

            // Set userlogin = yes (row 14)
            Row row14 = master.getRow(14);
            if (row14 != null) {
                row14.createCell(2).setCellValue("yes");
            }

            // Set trade = yes (row 16)
            Row row16 = master.getRow(16);
            if (row16 != null) {
                row16.createCell(2).setCellValue("yes");
            }

            // Disable all others
            for (int i = 2; i <= 17; i++) {
                if (i == 14 || i == 16) {
                    continue; // Keep userlogin and trade enabled

                                }Row r = master.getRow(i);
                if (r != null) {
                    r.createCell(2).setCellValue("no");
                }
            }
            System.out.println("Master: userlogin=yes, trade=yes, others=no");
        }

        // Clear trade sheet results
        Sheet tradeSheet = wb.getSheet("trade");
        if (tradeSheet != null) {
            for (int i = 1; i <= tradeSheet.getLastRowNum(); i++) {
                Row row = tradeSheet.getRow(i);
                if (row != null) {
                    row.createCell(8).setCellValue("");  // Clear rate
                    row.createCell(9).setCellValue("");  // Clear status
                    row.createCell(10).setCellValue(""); // Clear comment
                    row.createCell(11).setCellValue(""); // Clear req no
                }
            }
            System.out.println("Trade sheet results cleared.");
        }

        fis.close();
        FileOutputStream fos = new FileOutputStream(path);
        wb.write(fos);
        fos.close();
        wb.close();
        System.out.println("Excel updated successfully.");
    }
}
