package Winbull.trade;

import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;
import Utils.PropertyUtil;

public class ExcelDump {
    public static void main(String[] args) throws Exception {
        String path = PropertyUtil.getProperty("excelPath");
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = WorkbookFactory.create(fis);
        
        System.out.println("Available sheets:");
        for (int i = 0; i < wb.getNumberOfSheets(); i++) {
            System.out.println("- " + wb.getSheetAt(i).getSheetName());
        }
        
        Sheet master = wb.getSheet("Master");
        System.out.println("--- Master ---");
        for (int r = 0; r <= master.getLastRowNum(); r++) {
            Row row = master.getRow(r);
            if (row == null) continue;
            for (int c = 0; c < row.getLastCellNum(); c++) {
                Cell cell = row.getCell(c);
                System.out.print("[" + (cell == null ? "" : cell.toString()) + "]\t");
            }
            System.out.println();
        }

        Sheet sheet = wb.getSheet("trade");
        System.out.println("--- trade ---");
        for (int r = 0; r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            for (int c = 0; c < row.getLastCellNum(); c++) {
                Cell cell = row.getCell(c);
                System.out.print("[" + (cell == null ? "" : cell.toString()) + "]\t");
            }
            System.out.println();
        }
        wb.close();
        fis.close();
    }
}
