import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;

public class SetupEndToEnd {
    public static void main(String[] args) throws Exception {
        String path = "D:/Bullion/bull/Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = new XSSFWorkbook(fis);
        fis.close();

        // 1. Setup Master Sheet
        Sheet master = wb.getSheet("Master");
        System.out.println("Updating Master Sheet for End-to-End flow...");
        for (int i = 1; i <= master.getLastRowNum(); i++) {
            Row row = master.getRow(i);
            if (row == null) continue;
            Cell funcCell = row.getCell(1);
            if (funcCell == null) continue;
            String funcName = funcCell.toString().trim().toLowerCase();
            Cell execCell = row.getCell(2);
            if (execCell == null) execCell = row.createCell(2);
            
            // Enable ONLY pending order module
            if (funcName.equals("pendingorder")) {
                execCell.setCellValue("yes");
            } else {
                // Disable everything else
                execCell.setCellValue("no");
            }
        }

        // 2. Setup Pending Order Sheet (which will execute the 4 trading scenarios)
        Sheet po = wb.getSheet("pendingorder");
        if (po == null) po = wb.createSheet("pendingorder");
        
        // Setup header for Col 14 (BasedOn)
        Row header = po.getRow(0);
        if (header == null) header = po.createRow(0);
        header.createCell(14).setCellValue("BasedOn");

        // Clear existing rows
        for (int r = po.getLastRowNum(); r >= 1; r--) {
            Row row = po.getRow(r);
            if (row != null) po.removeRow(row);
        }

        // Row 1: Market Order (Weight-based)
        Row r1 = po.createRow(1);
        r1.createCell(0).setCellValue(1);
        r1.createCell(1).setCellValue("gold");
        r1.createCell(2).setCellValue("sell"); // sell so dealer buys? let's do sell
        r1.createCell(3).setCellValue("market");
        r1.createCell(4).setCellValue("1"); // qty
        r1.createCell(5).setCellValue("yes");
        r1.createCell(14).setCellValue("weight");

        // Row 2: Market Order (Amount-based)
        Row r2 = po.createRow(2);
        r2.createCell(0).setCellValue(2);
        r2.createCell(1).setCellValue("gold");
        r2.createCell(2).setCellValue("sell");
        r2.createCell(3).setCellValue("market");
        r2.createCell(4).setCellValue("15000"); // amount
        r2.createCell(5).setCellValue("yes");
        r2.createCell(14).setCellValue("amount");

        // Row 3: Limit Order (Weight-based)
        Row r3 = po.createRow(3);
        r3.createCell(0).setCellValue(3);
        r3.createCell(1).setCellValue("gold");
        r3.createCell(2).setCellValue("sell");
        r3.createCell(3).setCellValue("limit");
        r3.createCell(4).setCellValue("2"); // qty
        r3.createCell(5).setCellValue("yes");
        r3.createCell(14).setCellValue("weight");

        // Row 4: Limit Order (Amount-based)
        Row r4 = po.createRow(4);
        r4.createCell(0).setCellValue(4);
        r4.createCell(1).setCellValue("gold");
        r4.createCell(2).setCellValue("sell");
        r4.createCell(3).setCellValue("limit");
        r4.createCell(4).setCellValue("25000"); // amount
        r4.createCell(5).setCellValue("yes");
        r4.createCell(14).setCellValue("amount");

        FileOutputStream fos = new FileOutputStream(path);
        wb.write(fos);
        fos.close();
        wb.close();
        System.out.println("Excel updated for End-to-End execution seamlessly.");
    }
}
