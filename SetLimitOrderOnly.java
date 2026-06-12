import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.*;

/**
 * Quick utility: Sets Master sheet so only "limitorder" row has execution=yes
 * All other rows get execution=no
 */
public class SetLimitOrderOnly {
    public static void main(String[] args) throws Exception {
        String path = "D:/Bullion/bull/Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = new XSSFWorkbook(fis);
        fis.close();

        Sheet master = wb.getSheet("Master");
        if (master == null) {
            System.out.println("ERROR: Master sheet not found!");
            wb.close();
            return;
        }

        System.out.println("Master sheet rows: " + master.getLastRowNum());
        boolean foundLimitOrder = false;

        for (int i = 1; i <= master.getLastRowNum(); i++) {
            Row row = master.getRow(i);
            if (row == null) continue;

            Cell funcCell = row.getCell(1);
            Cell execCell = row.getCell(2);
            if (funcCell == null) continue;

            String funcName = funcCell.toString().trim().toLowerCase();
            System.out.print("Row " + i + " [" + funcName + "] -> ");

            if (execCell == null) execCell = row.createCell(2);

            if (funcName.equals("limitorder")) {
                execCell.setCellValue("yes");
                foundLimitOrder = true;
                System.out.println("YES (enabled)");
            } else {
                execCell.setCellValue("no");
                System.out.println("no (disabled)");
            }
        }

        if (!foundLimitOrder) {
            System.out.println("\nWARNING: 'limitorder' row not found in Master sheet. Adding it...");
            int newRowIdx = master.getLastRowNum() + 1;
            Row newRow = master.createRow(newRowIdx);
            newRow.createCell(1).setCellValue("limitorder");
            newRow.createCell(2).setCellValue("yes");
            System.out.println("Added limitorder row at index " + newRowIdx);
        }

        FileOutputStream fos = new FileOutputStream(path);
        wb.write(fos);
        fos.close();
        wb.close();
        System.out.println("\nExcel updated successfully. Only 'limitorder' is set to YES.");
    }
}
