import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;

/**
 * Creates the 'pendingorder' sheet in Bullion1.xlsx (if not present)
 * and sets Master so only 'pendingorder' row is YES.
 *
 * pendingorder sheet columns:
 *  0  Sno
 *  1  Commodity   (e.g. gold)
 *  2  Type        (buy / sell)
 *  3  Order Type  (market / limit / both)
 *  4  Qty
 *  5  Execution   (yes / no)
 *  6  [OUT] Rate
 *  7  [OUT] Market Toast
 *  8  [OUT] Market Book No
 *  9  [OUT] Limit Toast
 * 10  [OUT] Limit Book No
 * 11  [OUT] Limit Confirm
 * 12  [OUT] Deliver Status
 * 13  [OUT] Deliver Comment
 */
public class SetupPendingOrder {
    public static void main(String[] args) throws Exception {
        String path = "D:/Bullion/bull/Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = new XSSFWorkbook(fis);
        fis.close();

        // ── 1. Create or clear pendingorder sheet ──
        Sheet po = wb.getSheet("pendingorder");
        if (po == null) {
            po = wb.createSheet("pendingorder");
            System.out.println("Created 'pendingorder' sheet.");
        } else {
            // Remove old rows (keep row 0 as header)
            for (int r = po.getLastRowNum(); r >= 1; r--) {
                Row row = po.getRow(r);
                if (row != null) po.removeRow(row);
            }
            System.out.println("Cleared existing 'pendingorder' data rows.");
        }

        // ── 2. Write header row ──
        Row header = po.getRow(0);
        if (header == null) header = po.createRow(0);
        String[] headers = {"Sno","Commodity","Type","OrderType","Qty","Execution",
                            "Rate","MarketToast","MarketBookNo",
                            "LimitToast","LimitBookNo","LimitConfirm",
                            "DeliverStatus","DeliverComment"};
        for (int c = 0; c < headers.length; c++) {
            Cell cell = header.createCell(c);
            cell.setCellValue(headers[c]);
        }

        // ── 3. Write two sample data rows ──
        // Row 1: gold, sell, both
        Row r1 = po.createRow(1);
        r1.createCell(0).setCellValue(1);
        r1.createCell(1).setCellValue("gold");
        r1.createCell(2).setCellValue("sell");
        r1.createCell(3).setCellValue("both");   // market + limit
        r1.createCell(4).setCellValue("1");
        r1.createCell(5).setCellValue("yes");

        // Row 2: silver, sell, market only
        Row r2 = po.createRow(2);
        r2.createCell(0).setCellValue(2);
        r2.createCell(1).setCellValue("silver");
        r2.createCell(2).setCellValue("sell");
        r2.createCell(3).setCellValue("market");
        r2.createCell(4).setCellValue("1");
        r2.createCell(5).setCellValue("yes");

        System.out.println("Sample data rows added.");

        // ── 4. Update Master sheet: only pendingorder = yes ──
        Sheet master = wb.getSheet("Master");
        boolean found = false;
        for (int i = 1; i <= master.getLastRowNum(); i++) {
            Row row = master.getRow(i);
            if (row == null) continue;
            Cell fc = row.getCell(1);
            Cell ec = row.getCell(2);
            if (fc == null) continue;
            if (ec == null) ec = row.createCell(2);
            String fn = fc.toString().trim().toLowerCase();
            if (fn.equals("pendingorder")) {
                ec.setCellValue("yes");
                found = true;
                System.out.println("Row " + i + " [pendingorder] -> YES");
            } else {
                ec.setCellValue("no");
                System.out.println("Row " + i + " [" + fn + "] -> no");
            }
        }
        if (!found) {
            // Add pending order row
            int nr = master.getLastRowNum() + 1;
            Row newRow = master.createRow(nr);
            newRow.createCell(1).setCellValue("pendingorder");
            newRow.createCell(2).setCellValue("yes");
            System.out.println("Added [pendingorder] row at " + nr + " -> YES");
        }

        FileOutputStream fos = new FileOutputStream(path);
        wb.write(fos);
        fos.close();
        wb.close();
        System.out.println("\n✔ Setup complete. Excel saved.");
    }
}
