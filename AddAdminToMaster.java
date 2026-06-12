import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileInputStream;
import java.io.FileOutputStream;

public class AddAdminToMaster {
    public static void main(String[] args) throws Exception {
        String path = "Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(path);
        Workbook wb = new XSSFWorkbook(fis);
        Sheet master = wb.getSheet("Master");
        if (master == null) {
            System.out.println("Master sheet not found!");
            return;
        }
        
        int lastRow = master.getLastRowNum();
        boolean exists = false;
        DataFormatter df = new DataFormatter();
        for (int i = 0; i <= lastRow; i++) {
            Row r = master.getRow(i);
            if (r != null && df.formatCellValue(r.getCell(1)).equalsIgnoreCase("admininfo")) {
                exists = true;
                r.createCell(2).setCellValue("yes");
                System.out.println("admininfo already exists at row " + i + ", set to yes.");
                break;
            }
        }
        
        if (!exists) {
            Row newRow = master.createRow(lastRow + 1);
            newRow.createCell(0).setCellValue(lastRow + 1);
            newRow.createCell(1).setCellValue("admininfo");
            newRow.createCell(2).setCellValue("yes");
            System.out.println("Added admininfo to Master sheet at row " + (lastRow + 1));
        }

        Sheet adminSheet = wb.getSheet("admininfo");
        if (adminSheet == null) {
            adminSheet = wb.createSheet("admininfo");
            Row header = adminSheet.createRow(0);
            header.createCell(0).setCellValue("S.No");
            header.createCell(1).setCellValue("Text");
            header.createCell(2).setCellValue("Active");
            header.createCell(3).setCellValue("Execute");
            header.createCell(4).setCellValue("Add");
            header.createCell(5).setCellValue("Edit");
            header.createCell(6).setCellValue("Edit Text");
            header.createCell(7).setCellValue("Delete");
            
            Row data = adminSheet.createRow(1);
            data.createCell(0).setCellValue(1);
            data.createCell(1).setCellValue("Admin Test Text");
            data.createCell(2).setCellValue("yes");
            data.createCell(3).setCellValue("yes");
            data.createCell(4).setCellValue("yes");
            data.createCell(5).setCellValue("no");
            data.createCell(6).setCellValue("Edited Text");
            data.createCell(7).setCellValue("no");
            System.out.println("Created admininfo sheet with sample data.");
        }
        
        FileOutputStream fos = new FileOutputStream(path);
        wb.write(fos);
        wb.close();
        fis.close();
        System.out.println("Bullion1.xlsx updated successfully.");
    }
}
