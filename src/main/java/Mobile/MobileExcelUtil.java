package Mobile;

import org.apache.poi.ss.usermodel.*;
import Winbull.trade.ExcelUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * MobileExcelUtil
 *
 * Reads execution control from the "Mobileresponseview" sheet
 * and writes pass/fail/status results back after each module completes.
 *
 * Actual Sheet Column Layout (as set up in Bullion Excel):
 * ┌──────┬──────────────┬───────────┬──────────┬──────────┬──────────┬──────────────────────┐
 * │  A   │      B       │     C     │    D     │    E     │    F     │          G           │
 * │ S.No │ Function     │ Execute   │ Status   │ PassCount│ FailCount│ Timestamp            │
 * └──────┴──────────────┴───────────┴──────────┴──────────┴──────────┴──────────────────────┘
 *
 * Col 0 (A): S.No       — informational, not read
 * Col 1 (B): Function   — module name: userlogin / register / marquee / popup / trade
 * Col 2 (C): Execute    — yes → run | no → skip
 * Col 3 (D): Status     [WRITTEN] PASS / FAIL / PARTIAL / SKIP
 * Col 4 (E): PassCount  [WRITTEN] total pass count across all devices
 * Col 5 (F): FailCount  [WRITTEN] total fail count across all devices
 * Col 6 (G): Timestamp  [WRITTEN] date-time of completion
 *
 * NOTE: Device profiles are configured in mobile.properties (mobileDevices=...).
 *       The sheet controls WHICH MODULES run. Properties control WHICH DEVICES.
 */
public class MobileExcelUtil {

    /** Sheet name in the Bullion Excel workbook */
    public static final String SHEET_NAME = "Mobileresponseview";

    // ── Column Indices (matching actual sheet) ────────────────────────────────
    public static final int COL_SNO       = 0;  // A - S.No
    public static final int COL_MODULE    = 1;  // B - Function
    public static final int COL_EXECUTE   = 2;  // C - Execute
    public static final int COL_STATUS    = 3;  // D - Status     [WRITTEN]
    public static final int COL_PASS      = 4;  // E - PassCount  [WRITTEN]
    public static final int COL_FAIL      = 5;  // F - FailCount  [WRITTEN]
    public static final int COL_TIMESTAMP = 6;  // G - Timestamp  [WRITTEN]

    private static Sheet mobileSheet;

    // ── Sheet Loader ──────────────────────────────────────────────────────────

    /**
     * Loads the "Mobileresponseview" sheet from the already-opened ExcelUtils workbook.
     * Must be called AFTER ExcelUtils.openExcel().
     *
     * @return true if sheet found successfully, false otherwise
     */
    public static boolean loadSheet() {
        if (ExcelUtils.workbook == null) {
            System.out.println("[MobileExcelUtil] ERROR: Workbook not open. "
                + "Call ExcelUtils.openExcel() first.");
            return false;
        }
        mobileSheet = ExcelUtils.workbook.getSheet(SHEET_NAME);
        if (mobileSheet == null) {
            System.out.println("[MobileExcelUtil] ERROR: Sheet '"
                + SHEET_NAME + "' not found in workbook.");
            return false;
        }
        System.out.println("[MobileExcelUtil] Sheet '" + SHEET_NAME
            + "' loaded. Data rows: " + mobileSheet.getLastRowNum());
        return true;
    }

    // ── Row Model ─────────────────────────────────────────────────────────────

    /**
     * Represents one data row from the Mobileresponseview sheet.
     * Device is NOT stored here — devices come from mobile.properties.
     */
    public static class MobileRow {
        public final int    rowNum;   // 1-based row index in the sheet
        public final String module;   // module name from column B
        public final String execute;  // "yes" or "no" from column C

        public MobileRow(int rowNum, String module, String execute) {
            this.rowNum  = rowNum;
            this.module  = module;
            this.execute = execute;
        }

        /** @return true if execute column is "yes" (case-insensitive) */
        public boolean shouldExecute() {
            return "yes".equalsIgnoreCase(execute);
        }

        @Override
        public String toString() {
            return "[Row " + rowNum + "] Module=" + module + " | Execute=" + execute;
        }
    }

    // ── Read Operations ───────────────────────────────────────────────────────

    /**
     * Reads all data rows from the Mobileresponseview sheet (skips header row 0).
     * Rows with empty Function/Module column are ignored.
     *
     * @return Ordered list of MobileRow objects
     */
    public static List<MobileRow> getExecutionRows() {
        List<MobileRow> rows = new ArrayList<>();
        if (mobileSheet == null) {
            System.out.println("[MobileExcelUtil] Sheet not loaded. Call loadSheet() first.");
            return rows;
        }

        DataFormatter formatter = new DataFormatter();
        int lastRow = mobileSheet.getLastRowNum();
        System.out.println("[MobileExcelUtil] Reading " + lastRow + " data row(s)...");

        for (int i = 1; i <= lastRow; i++) {
            Row row = mobileSheet.getRow(i);
            if (row == null) continue;

            String module  = formatter.formatCellValue(row.getCell(COL_MODULE)).trim();
            String execute = formatter.formatCellValue(row.getCell(COL_EXECUTE)).trim();

            if (module.isEmpty()) {
                System.out.println("[MobileExcelUtil] Row " + i + " skipped (empty module).");
                continue;
            }

            MobileRow mr = new MobileRow(i, module, execute);
            rows.add(mr);
            System.out.println("[MobileExcelUtil] Loaded -> " + mr);
        }
        return rows;
    }

    // ── Write Operations ──────────────────────────────────────────────────────

    /**
     * Writes aggregated execution result back to the sheet row.
     * Fills: Status (D), PassCount (E), FailCount (F), Timestamp (G).
     *
     * Status logic (caller decides):
     *   "PASS"    → all devices passed
     *   "FAIL"    → all devices failed
     *   "PARTIAL" → mixed results across devices
     *   "SKIP"    → execute = no
     *
     * @param rowNum  1-based row index (from MobileRow.rowNum)
     * @param status  "PASS" / "FAIL" / "PARTIAL" / "SKIP"
     * @param pass    Total passed steps across all devices
     * @param fail    Total failed steps across all devices
     */
    public static void writeResult(int rowNum, String status, int pass, int fail) {
        if (mobileSheet == null) {
            System.out.println("[MobileExcelUtil] Cannot write — sheet not loaded.");
            return;
        }

        Row row = mobileSheet.getRow(rowNum);
        if (row == null) row = mobileSheet.createRow(rowNum);

        setCellValue(row, COL_STATUS,    status);
        setCellValue(row, COL_PASS,      String.valueOf(pass));
        setCellValue(row, COL_FAIL,      String.valueOf(fail));
        setCellValue(row, COL_TIMESTAMP, LocalDateTime.now().toString());

        System.out.println("[MobileExcelUtil] Written -> Row " + rowNum
            + " | Status=" + status + " | PASS=" + pass + " | FAIL=" + fail);

        // --- Also update Master sheet ---
        try {
            String moduleName = new DataFormatter().formatCellValue(row.getCell(COL_MODULE)).trim();
            updateMasterSheet(moduleName, pass, fail);
        } catch (Exception e) {
            System.out.println("[MobileExcelUtil] Warning: Could not update Master sheet: " + e.getMessage());
        }
    }

    /**
     * Finds the module row in the Master sheet and updates its status.
     */
    private static void updateMasterSheet(String moduleName, int pass, int fail) {
        Sheet master = ExcelUtils.masterSheet;
        if (master == null) return;

        DataFormatter formatter = new DataFormatter();
        int lastRow = master.getLastRowNum();
        String resultStr = "PASS - " + pass + " FAIL - " + fail;

        for (int i = 1; i <= lastRow; i++) {
            Row row = master.getRow(i);
            if (row == null) continue;

            String function = formatter.formatCellValue(row.getCell(1)).trim(); // Column B
            if (function.equalsIgnoreCase(moduleName)) {
                setCellValue(row, 3, resultStr); // Column D
                System.out.println("[MobileExcelUtil] Master Sheet Updated -> " + moduleName + " [" + resultStr + "]");
                break;
            }
        }
    }

    /**
     * Marks a row as SKIP (execute flag was 'no').
     *
     * @param rowNum 1-based row index in the sheet
     */
    public static void writeSkip(int rowNum) {
        if (mobileSheet == null) return;

        Row row = mobileSheet.getRow(rowNum);
        if (row == null) row = mobileSheet.createRow(rowNum);

        setCellValue(row, COL_STATUS,    "SKIP");
        setCellValue(row, COL_PASS,      "0");
        setCellValue(row, COL_FAIL,      "0");
        setCellValue(row, COL_TIMESTAMP, LocalDateTime.now().toString());

        System.out.println("[MobileExcelUtil] Written -> Row " + rowNum + " | Status=SKIP");
    }

    // ── Private Helper ────────────────────────────────────────────────────────

    private static void setCellValue(Row row, int colIndex, String value) {
        Cell cell = row.getCell(colIndex);
        if (cell == null) cell = row.createCell(colIndex);
        cell.setCellValue(value);
    }
}
