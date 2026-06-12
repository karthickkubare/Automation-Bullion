import org.apache.poi.ss.usermodel.*;
import java.io.*;

public class ReadAllData {
    public static void main(String[] args) throws Exception {
        Workbook wb = WorkbookFactory.create(new File("D:/work practise/Bullion1.xlsx"));
        DataFormatter fmt = new DataFormatter();

        String[] sheets = {"Master", "login", "userlogin", "RcommodityType", "commoditymaster",
                           "commoditygrp", "rpanelset", "Marquee", "Popup", "newsevents",
                           "admininfo", "trade", "register", "tradersheet", "Premium",
                           "Customergrp", "Cusmargin"};

        for (String sheetName : sheets) {
            Sheet s = wb.getSheet(sheetName);
            if (s == null) { System.out.println("Sheet MISSING: " + sheetName); continue; }
            System.out.println("\n=== " + sheetName + " (rows=" + s.getLastRowNum() + ") ===");
            for (int i = 0; i <= Math.min(s.getLastRowNum(), 8); i++) {
                Row r = s.getRow(i);
                if (r == null) continue;
                StringBuilder sb = new StringBuilder("  Row" + i + ": ");
                for (int j = 0; j < Math.min(r.getLastCellNum(), 16); j++) {
                    String v = fmt.formatCellValue(r.getCell(j));
                    if (!v.isEmpty()) sb.append("[").append(j).append(":").append(v).append("] ");
                }
                System.out.println(sb);
            }
        }
        wb.close();
    }
}
