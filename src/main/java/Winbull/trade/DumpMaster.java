package Winbull.trade;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;

public class DumpMaster {
    public static void main(String[] args) {
        try {
            FileInputStream fis = new FileInputStream("D:/work practise/BullionLite.xlsx");
            Workbook wb = WorkbookFactory.create(fis);
            Sheet sheet = wb.getSheet("commoditymaster");
            Row header = sheet.getRow(0);
            Row row1 = sheet.getRow(1);
            
            for (int i = 0; i < header.getLastCellNum(); i++) {
                Cell hCell = header.getCell(i);
                Cell rCell = row1.getCell(i);
                String hStr = (hCell != null) ? hCell.toString() : "null";
                String rStr = (rCell != null) ? rCell.toString() : "null";
                System.out.println("Col " + i + ": " + hStr + " = " + rStr);
            }
            wb.close();
            fis.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
