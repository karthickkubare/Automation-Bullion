package Winbull.trade;

import java.io.FileInputStream;
import java.io.FileOutputStream;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.util.ArrayList;
import java.util.List;
import org.apache.poi.ss.usermodel.*;

public class ExcelUtils {

    public static Workbook workbook;
    public static Sheet masterSheet;
    public static Sheet loginSheet;
    public static Sheet RcomtypeSheet;
    public static Sheet commaster;
    public static Sheet comgrp;
    public static Sheet traderSheet;
    public static Sheet premiumSheet;
    public static Sheet cusgrpSheet;
    public static Sheet cusmarginSheet;
    public static Sheet rpanelsetSheet;
    public static Sheet marqueeSheet;
    public static Sheet popupSheet;
    public static Sheet newsEventsSheet;
    public static Sheet admininfoSheet;
    public static Sheet usersheet;
    public static Sheet regissheet;
    public static Sheet tradesheet;
    public static Sheet adminuserSheet;
    public static Sheet bookreqsheet;
    public static Sheet pendingorderSheet;

    public static void openExcel(String path) throws Exception {

        Runtime.getRuntime().exec("taskkill /F /IM excel.exe");
        FileInputStream fis = new FileInputStream(path);
        workbook = new XSSFWorkbook(fis);

        masterSheet = workbook.getSheet("Master");
        loginSheet = workbook.getSheet("login");          // actual: login
        traderSheet = workbook.getSheet("tradersheet");
        premiumSheet = workbook.getSheet("Premium");
        RcomtypeSheet = workbook.getSheet("RcommodityType");
        commaster = workbook.getSheet("commoditymaster");
        comgrp = workbook.getSheet("commoditygrp");
        cusgrpSheet = workbook.getSheet("Customergrp");
        cusmarginSheet = workbook.getSheet("Cusmargin");
        rpanelsetSheet = workbook.getSheet("rpanelset");
        marqueeSheet = workbook.getSheet("Marquee");         // actual: Marquee
        popupSheet = workbook.getSheet("Popup");           // actual: Popup
        newsEventsSheet = workbook.getSheet("newsevents");
        admininfoSheet = workbook.getSheet("admininfo");
        usersheet = workbook.getSheet("userlogin");
        regissheet = workbook.getSheet("register");
        tradesheet = workbook.getSheet("trade");
        adminuserSheet = workbook.getSheet("adminuser");       // may be null — handled per module
        bookreqsheet = workbook.getSheet("bookreq");         // may be null
        pendingorderSheet = workbook.getSheet("pendingorder"); // may be null

        fis.close();
        loadMasterData();
    }

    public static List<String> functions = new ArrayList<>();
    public static List<String> execution = new ArrayList<>();

    private static void loadMasterData() {

        int rows = masterSheet.getLastRowNum();
        System.out.println(rows);
        functions.clear();
        execution.clear();

        for (int i = 1; i <= rows; i++) {

            Row row = masterSheet.getRow(i);
            if (row == null) {
                continue;
            }

            Cell functionCell = row.getCell(1);
            Cell executeCell = row.getCell(2);

            if (functionCell == null || executeCell == null) {
                continue;
            }

            String functionName = functionCell.toString().trim();
            String executeFlag = executeCell.toString().trim();

            functions.add(functionName);
            execution.add(executeFlag);
        }
    }

    public static void writeLoginResult(int rowNum, String status, String message) {

        Row row = loginSheet.getRow(rowNum);
        if (row == null) {
            row = loginSheet.createRow(rowNum);
        }

        row.createCell(3).setCellValue(status);
        row.createCell(4).setCellValue(message);
    }

    public static void writetraderResult(int rowNum, String status, String message) {

        Row row = traderSheet.getRow(rowNum);
        if (row == null) {
            row = traderSheet.createRow(rowNum);
        }

        row.createCell(17).setCellValue(status);

    }

    public static void writerctypeResult(int rowNum, String status, String message) {

        Row row = RcomtypeSheet.getRow(rowNum);
        if (row == null) {
            row = RcomtypeSheet.createRow(rowNum);
        }

        row.createCell(13).setCellValue(status);

    }

    public static void writecommastResult(int rowNum, String status, String message) {

        Row row = commaster.getRow(rowNum);
        if (row == null) {
            row = commaster.createRow(rowNum);
        }

        row.createCell(21).setCellValue(status);

    }

    public static void writecomgrpResult(int rowNum, String status, String message) {

        Row row = comgrp.getRow(rowNum);
        if (row == null) {
            row = comgrp.createRow(rowNum);
        }

        row.createCell(11).setCellValue(status);

    }

    public static void writebookreqResult(int rowNum, String status, String message) {

        Row row = bookreqsheet.getRow(rowNum);
        if (row == null) {
            row = bookreqsheet.createRow(rowNum);
        }

        row.createCell(4).setCellValue(status);

    }

    public static void writeregisResult(int rowNum, String status, String message) {

        Row row = regissheet.getRow(rowNum);
        if (row == null) {
            row = regissheet.createRow(rowNum);
        }

        row.createCell(12).setCellValue(status);
        row.createCell(13).setCellValue(message);

    }

    public static void writetradeResult(int rowNum, String rate, String status, String comment, String reqNo) {

        Row row = tradesheet.getRow(rowNum);
        if (row == null) {
            row = tradesheet.createRow(rowNum);
        }

        row.createCell(8).setCellValue(rate);     // Col 8 = rate
        row.createCell(9).setCellValue(status);    // Col 9 = status
        row.createCell(10).setCellValue(comment);  // Col 10 = comment
        row.createCell(11).setCellValue(reqNo);    // Col 11 = req no
    }

    public static void writecomgrpedit(int rowNum, String newname, String message) {

        Row row = comgrp.getRow(rowNum);
        if (row == null) {
            row = comgrp.createRow(rowNum);
        }
        row.createCell(1).setCellValue(newname);

    }

    public static void writemarginResult(int rowNum, String status, String message) {

        Row row = cusmarginSheet.getRow(rowNum);
        if (row == null) {
            row = cusmarginSheet.createRow(rowNum);
        }

        row.createCell(6).setCellValue(status);

    }

    public static void writeuserLoginResult(int rowNum, String status, String message) {

        Row row = usersheet.getRow(rowNum);
        if (row == null) {
            row = usersheet.createRow(rowNum);
        }

        row.createCell(3).setCellValue(status);
        row.createCell(4).setCellValue(message);

    }

    public static void writepremResult(int rowNum, String status, String message) {

        Row row = premiumSheet.getRow(rowNum);
        if (row == null) {
            row = premiumSheet.createRow(rowNum);
        }

        row.createCell(11).setCellValue(status);

    }

    public static void updateMaster(int rowIndex, int pass, int fail) {

        Row row = masterSheet.getRow(rowIndex);

        if (row == null) {
            row = masterSheet.createRow(rowIndex);
        }

        String result = "PASS - " + pass + " FAIL - " + fail;

        row.createCell(3).setCellValue(result);
    }

    public static void updatecomgrpname(int rowIndex, String edname) {

        Row row = comgrp.getRow(rowIndex);

        if (row == null) {
            row = comgrp.createRow(rowIndex);
        }

        String name = edname;
        System.out.println(name);
        row.createCell(1).setCellValue(name);
    }

    public static void updaterpaneltypeincommaster(int rowIndex, String rpanelType) {
        Row row = commaster.getRow(rowIndex);
        if (row == null) {
            row = commaster.createRow(rowIndex);
        }
        // Create a header if it's the first row
        if (rowIndex == 1) {
            Row headerRow = commaster.getRow(0);
            if (headerRow != null) {
                headerRow.createCell(20).setCellValue("rpanle type");
            }
        }
        // Writing to column index 20 (U)
        row.createCell(20).setCellValue(rpanelType);
    }

    public static void updatecommasedme(int rowIndex, String edname) {

        Row row = commaster.getRow(rowIndex);

        if (row == null) {
            row = commaster.createRow(rowIndex);
        }

        String name = edname;

        row.createCell(1).setCellValue(name);
    }

    public static void updatecomgrpedme(int rowIndex, String edname) {

        Row row = comgrp.getRow(rowIndex);

        if (row == null) {
            row = comgrp.createRow(rowIndex);
        }

        String name = edname;

        row.createCell(1).setCellValue(name);
    }

    public static void deletecomgrprow(String name) {

        int lastRowNum = comgrp.getLastRowNum();

        for (int i = 0; i <= lastRowNum; i++) {

            Row row = comgrp.getRow(i);

            if (row == null) {
                continue;
            }

            Cell cell = row.getCell(1);
            String execu = row.getCell(2).getStringCellValue();// Column index 1 (same as your update)

            if (cell != null && cell.getCellType() == CellType.STRING) {

                if (cell.getStringCellValue().equalsIgnoreCase(name)) {
                    if (execu.equalsIgnoreCase("yes")) {
                        comgrp.removeRow(row);
                    }

                    break;
                }
            }
        }
    }

    public static void writecusgrpResult(int rowNum, String status, String message) {

        Row row = cusgrpSheet.getRow(rowNum);
        if (row == null) {
            row = cusgrpSheet.createRow(rowNum);
        }

        row.createCell(10).setCellValue(status);

    }

    public static void writerpanelsetResult(int rowNum, String status, String message) {

        Row row = rpanelsetSheet.getRow(rowNum);
        if (row == null) {
            row = rpanelsetSheet.createRow(rowNum);
        }

        row.createCell(6).setCellValue(status);

    }

    public static void writemarqueeResult(int rowNum, String status, String message) {

        Row row = marqueeSheet.getRow(rowNum);
        if (row == null) {
            row = marqueeSheet.createRow(rowNum);
        }

        row.createCell(8).setCellValue(status);

    }

    public static void writepopupResult(int rowNum, String status, String message) {

        Row row = popupSheet.getRow(rowNum);
        if (row == null) {
            row = popupSheet.createRow(rowNum);
        }

        row.createCell(10).setCellValue(status);

    }

    public static void writenewsEventsResult(int rowNum, String status, String message) {
        Row row = newsEventsSheet.getRow(rowNum);
        if (row == null) {
            row = newsEventsSheet.createRow(rowNum);
        }
        row.createCell(9).setCellValue(status);
        row.createCell(10).setCellValue(message);
    }

    public static void writeadmininfoResult(int rowNum, String status, String message) {
        Row row = admininfoSheet.getRow(rowNum);
        if (row == null) {
            row = admininfoSheet.createRow(rowNum);
        }
        // Assuming column 8 for status and 9 for message based on pattern
        row.createCell(8).setCellValue(status);
        row.createCell(9).setCellValue(message);
    }

    public static void writeadminuserResult(int rowNum, String status, String message) {
        Row row = adminuserSheet.getRow(rowNum);
        if (row == null) {
            row = adminuserSheet.createRow(rowNum);
        }
        row.createCell(6).setCellValue(status); // Column 6 for Status
        row.createCell(7).setCellValue(message); // Column 7 for Message
    }

    /**
     * Writes limit order results back to the trade sheet. Col 12 = alert
     * message (from user panel popup) Col 13 = book number (from admin Limit
     * Order table) Col 14 = confirmation result (Pass/Fail/Pending) Col 15 =
     * comment / toggle message after admin confirms
     */
    public static void writelimitOrderResult(int rowNum, String alertMsg, String bookNo,
            String confirmResult, String comment) {
        Row row = tradesheet.getRow(rowNum);
        if (row == null) {
            row = tradesheet.createRow(rowNum);
        }
        row.createCell(12).setCellValue(alertMsg);
        row.createCell(13).setCellValue(bookNo);
        row.createCell(14).setCellValue(confirmResult);
        row.createCell(15).setCellValue(comment);
    }

    /**
     * Writes pending order results to the pendingorder sheet. Col 6 = live rate
     * at time of order Col 7 = market order toast/alert message Col 8 = market
     * order book number Col 9 = limit order toast/alert message Col 10 = limit
     * order book number Col 11 = limit order admin confirm status Col 12 =
     * deliver result (Pass / Fail) Col 13 = deliver toggle/comment message
     */
    public static void writePendingOrderResult(int rowNum, String rate, String marketToast,
            String marketBookNo, String limitToast, String limitBookNo,
            String deliverResult, String deliverComment) {
        Row row = pendingorderSheet.getRow(rowNum);
        if (row == null) {
            row = pendingorderSheet.createRow(rowNum);
        }
        row.createCell(6).setCellValue(rate);
        row.createCell(7).setCellValue(marketToast);
        row.createCell(8).setCellValue(marketBookNo);
        row.createCell(9).setCellValue(limitToast);
        row.createCell(10).setCellValue(limitBookNo);
        row.createCell(11).setCellValue(""); // limit confirm — set separately if needed
        row.createCell(12).setCellValue(deliverResult);
        row.createCell(13).setCellValue(deliverComment);
    }

    public static void saveExcel(String path) throws Exception {

        FileOutputStream fos = new FileOutputStream(path);
        workbook.write(fos);
        fos.close();
    }

    public static void closeExcel() throws Exception {
        workbook.close();
    }

}
