package Winbull.trade;
import org.apache.poi.ss.usermodel.*;
import java.io.FileInputStream;

public class ListSheets {
    public static void main(String[] args) throws Exception {
        String path = "D:\\work practise\\Bullion1.xlsx";
        FileInputStream fis = new FileInputStream(path);
        Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(fis);
        System.out.println("=== All Sheet Names ===");
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            System.out.println(workbook.getSheetName(i));
        }
        workbook.close();
        fis.close();
    }
}
