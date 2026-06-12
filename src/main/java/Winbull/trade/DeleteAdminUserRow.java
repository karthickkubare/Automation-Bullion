package Winbull.trade;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import Utils.PropertyUtil;

public class DeleteAdminUserRow {
    public static void main(String[] args) throws Exception {
        String path = "D:/work practise/Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = WorkbookFactory.create(fis);

        Sheet master = wb.getSheet("Master");
        if (master != null) {
            for (int i = 1; i <= master.getLastRowNum(); i++) {
                Row r = master.getRow(i);
                if (r != null) {
                    Cell c = r.getCell(1);
                    if (c != null && c.getStringCellValue().trim().equalsIgnoreCase("adminuser")) {
                        master.removeRow(r);
                        System.out.println("Deleted adminuser row from Master Sheet.");
                    }
                }
            }
        }
        
        fis.close();
        FileOutputStream fos = new FileOutputStream(path);
        wb.write(fos);
        fos.close();
        wb.close();
    }
}
