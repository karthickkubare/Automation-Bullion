package Mobile;

import Mobile.modules.MobileMarquee;
import Mobile.modules.MobilePopup;
import Mobile.modules.MobileUserLogin;

import Utils.PropertyUtil;
import Winbull.trade.ExcelUtils;
import Winbull.trade.Main;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.WebDriver;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

/**
 * MobileMain – Entry Point for Mobile Responsive Automation Suite
 * ────────────────────────────────────────────────────────────────
 *
 * Data-Driven via TWO sources:
 *
 *  1. Excel "Mobileresponseview" sheet → which MODULES to run (Execute = yes/no)
 *     Modules supported: userlogin | register | marquee | popup | trade
 *
 *  2. mobile.properties → which DEVICES to test
 *     Property: mobileDevices=IPHONE_SE,SAMSUNG_GALAXY,IPAD
 *
 * Execution Flow:
 *   1. Resolve project mode (trade / lite) → set Excel path.
 *   2. Open Bullion Excel → load "Mobileresponseview" sheet.
 *   3. Read module rows from sheet → skip rows where Execute=no.
 *   4. Read device list from mobile.properties.
 *   5. For each MODULE (Execute=yes):
 *        a. Create driver for each DEVICE.
 *        b. Run module on that device → collect pass/fail.
 *        c. Quit driver.
 *        d. After all devices done → write aggregated result to Excel.
 *        e. Save Excel.
 *   6. Flush ExtentReport → MobileResponsiveReport.html.
 *
 * Run:
 *   mvn exec:java -Dexec.mainClass="Mobile.MobileMain" -Dexec.args="trade"
 *   mvn exec:java -Dexec.mainClass="Mobile.MobileMain" -Dexec.args="lite"
 *
 * NOTE: User-side automation only. Admin modules are NOT touched.
 */
public class MobileMain {

    static class ModuleStat {
        String moduleName;
        String startTime;
        String endTime;
        String execStatus;
        String finalStatus;
    }

    public static void main(String[] args) throws Exception {

        java.time.format.DateTimeFormatter timeFormatter = java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss");

        // ── 1. Resolve project mode ───────────────────────────────────────────
        String mode = (args.length > 0) ? args[0].toLowerCase().trim() : "";
        if (!mode.equals("trade") && !mode.equals("lite")) {
            System.out.println("============================================================");
            System.out.println("                 AUTOMATION TEST SUITE                      ");
            System.out.println("============================================================");
            System.out.println("  1. Admin");
            System.out.println("  2. User Panel");
            System.out.println("  3. Mobile Responseview");
            System.out.println("  4. Mobile Application");
            System.out.println("============================================================");
            System.out.print("Enter choice (1 for trade, 2 for lite): ");
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            String choice = scanner.nextLine().trim();
            mode = choice.equals("1") ? "trade" : "lite";
            scanner.close();
        } else {
            // Print titles when auto-running
            System.out.println("============================================================");
            System.out.println("                 AUTOMATION TEST SUITE                      ");
            System.out.println("============================================================");
            System.out.println("  1. Admin");
            System.out.println("  2. User Panel");
            System.out.println("  3. Mobile Responseview");
            System.out.println("  4. Mobile Application");
            System.out.println("============================================================");
        }
        PropertyUtil.setProjectMode(mode);

        // ── 2. Load mobile.properties ─────────────────────────────────────────
        Properties mobileProps = loadMobileProperties();
        String reportPath  = mobileProps.getProperty("mobileReportPath",  "MobileResponsiveReport.html");
        String reportTitle = mobileProps.getProperty("mobileReportTitle", "Bullion Mobile Responsive Report");
        String reportName  = mobileProps.getProperty("mobileReportName",  "Bullion Mobile");
        String devicesCsv  = mobileProps.getProperty("mobileDevices",     "IPHONE_SE,SAMSUNG_GALAXY,IPAD");

        // ── 3. Initialize ExtentReport ────────────────────────────────────────
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
        spark.config().setDocumentTitle(reportTitle);
        spark.config().setReportName(reportName + " - " + mode.toUpperCase());

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        Main.extent        = extent;
        Main.sparkReporter = spark;

        // ── 4. Open Bullion Excel ─────────────────────────────────────────────
        String excelPath = PropertyUtil.getExcelPath();
        ExcelUtils.openExcel(excelPath);

        // ── 5. Load Mobileresponseview sheet ─────────────────────────────────
        if (!MobileExcelUtil.loadSheet()) {
            System.out.println("[MobileMain] FATAL: 'Mobileresponseview' sheet not found. Aborting.");
            extent.flush();
            return;
        }

        List<MobileExcelUtil.MobileRow> moduleRows = MobileExcelUtil.getExecutionRows();
        if (moduleRows.isEmpty()) {
            System.out.println("[MobileMain] No rows in 'Mobileresponseview'. Nothing to run.");
            extent.flush();
            return;
        }

        // ── 6. Parse device list ──────────────────────────────────────────────
        String[]       deviceKeys = devicesCsv.split(",");
        DeviceProfile[] devices   = resolveDevices(deviceKeys);

        java.util.List<ModuleStat> stats = new java.util.ArrayList<>();

        // ── 6.5. Initialize WebDrivers for all devices (keeps them open for full suite) ──
        java.util.Map<DeviceProfile, WebDriver> activeDrivers = new java.util.HashMap<>();
        for (DeviceProfile device : devices) {
            try {
                activeDrivers.put(device, MobileViewUtil.createMobileDriver(device));
            } catch (Exception e) {
                System.out.println("[MobileMain] Failed to initialize driver for " + device.getDisplayName() + ": " + e.getMessage());
            }
        }

        // ── 7. Loop each MODULE row from sheet ────────────────────────────────
        for (MobileExcelUtil.MobileRow mr : moduleRows) {
            ModuleStat stat = new ModuleStat();
            stat.moduleName = capitalize(mr.module);
            stat.startTime = java.time.LocalTime.now().format(timeFormatter);

            String C_RESET  = "\u001B[0m";
            String C_CYAN   = "\u001B[36m";
            String C_BOLD   = "\u001B[1m";
            String C_ORANGE = "\u001B[38;5;208m";
            String C_GREEN  = "\u001B[32m";
            String C_RED    = "\u001B[31m";

            System.out.println("\n" + C_CYAN + C_BOLD + "--- RUNNING MODULE: " + stat.moduleName + " ---" + C_RESET);

            // Skip if Execute = no
            if (!mr.shouldExecute()) {
                stat.endTime = java.time.LocalTime.now().format(timeFormatter);
                stat.execStatus = "Skipped";
                stat.finalStatus = "SKIP";
                stats.add(stat);
                
                MobileExcelUtil.writeSkip(mr.rowNum);
                ExcelUtils.saveExcel(excelPath);

                System.out.println(C_ORANGE + "  ⏭ SKIP: " + mr.module + " (Execute = 'no')" + C_RESET);
                Main.test = extent.createTest("SKIP: " + mr.module);
                Main.test.log(Status.SKIP,
                    "Module '" + mr.module + "' skipped — Execute = 'no' in Mobileresponseview.");
                continue;
            }

            stat.execStatus = "Executed";
            int totalPass = 0;
            int totalFail = 0;

            for (DeviceProfile device : devices) {
                Main.test = extent.createTest(
                    "[" + device.getDisplayName() + "] " + capitalize(mr.module));
                Main.test.log(Status.INFO,
                    "Running " + mr.module + " on " + device.getSummary());

                WebDriver driver = activeDrivers.get(device);
                if (driver == null) {
                    System.out.println("[ERROR] Driver not available for " + device.getDisplayName());
                    totalFail++;
                    continue;
                }

                try {
                    int[] result = runModule(driver, device, mr.module);
                    totalPass += result[0];
                    totalFail += result[1];

                    String devStatus = deriveStatus(result[0], result[1]);
                    logToReport(devStatus, mr.module, result, device);

                } catch (Exception ex) {
                    System.out.println("[ERROR] " + device.getDisplayName()
                        + " | " + mr.module + " | " + ex.getMessage());
                    if (Main.test != null)
                        Main.test.log(Status.FAIL,
                            "Exception on " + device.getSummary() + ": " + ex.getMessage());
                    totalFail++;
                }
            } // end devices loop

            String aggregateStatus = deriveStatus(totalPass, totalFail);
            stat.endTime = java.time.LocalTime.now().format(timeFormatter);
            stat.finalStatus = aggregateStatus;
            stats.add(stat);

            MobileExcelUtil.writeResult(mr.rowNum, aggregateStatus, totalPass, totalFail);
            ExcelUtils.saveExcel(excelPath);
        }

        // ── 7.5. Quit all active drivers after all modules finish ─────────────
        for (WebDriver driver : activeDrivers.values()) {
            if (driver != null) {
                try { driver.quit(); } catch (Exception ignored) {}
            }
        }

        // ── 8. Final save and report flush ────────────────────────────────────
        try { ExcelUtils.saveExcel(excelPath); } catch (Exception ignored) {}
        Thread.sleep(1000);
        extent.flush();

        // ── 9. Print Formatted Summary ────────────────────────────────────────
        String RESET = "\u001B[0m";
        String GREEN = "\u001B[32m";
        String RED   = "\u001B[31m";
        String ORANGE = "\u001B[38;5;208m";
        String L_ORANGE = "\u001B[38;5;214m";

        System.out.println("\n");
        System.out.println("=======================================================================================");
        System.out.println("                             MODULE EXECUTION SUMMARY                                  ");
        System.out.println("=======================================================================================");
        System.out.printf("%-20s %-15s %-15s %-20s %-10s%n", "Module Name", "Start Time", "End Time", "Execution Status", "Result");
        System.out.println("---------------------------------------------------------------------------------------");
        for (ModuleStat s : stats) {

            String resColor = RESET;
            String resSym   = "";
            if ("PASS".equals(s.finalStatus)) {
                resColor = GREEN;
                resSym   = "[PASS] ";
            } else if ("FAIL".equals(s.finalStatus)) {
                resColor = RED;
                resSym   = "[FAIL] ";
            } else if ("SKIP".equals(s.finalStatus)) {
                resColor = L_ORANGE;
                resSym   = "[SKIP] ";
            }

            String statusColor = "Executed".equals(s.execStatus) ? ORANGE : L_ORANGE;
            
            System.out.printf("%-20s %-15s %-15s " + statusColor + "%-20s" + RESET + " " + resColor + "%-10s" + RESET + "%n", 
                    s.moduleName, 
                    s.startTime, 
                    s.endTime, 
                    s.execStatus, 
                    resSym + s.finalStatus);
        }
        System.out.println("=======================================================================================");
        System.out.println(GREEN + "[OK]" + RESET + " ExtentReport HTML: " + reportPath);
        System.out.println(GREEN + "[OK]" + RESET + " Excel Result     : " + MobileExcelUtil.SHEET_NAME + " sheet updated");
        System.out.println("=======================================================================================");
    }

    // ── Module Dispatcher ─────────────────────────────────────────────────────

    /**
     * Dispatches to the correct mobile module class based on the module name
     * read from column B of the Mobileresponseview sheet.
     *
     * Supported values (case-insensitive):
     *   userlogin → MobileUserLogin
     *   register  → MobileRegister
     *   marquee   → MobileMarquee
     *   popup     → MobilePopup
     *   trade     → MobileTrade
     *
     * @param driver Active mobile-emulated WebDriver
     * @param device Current DeviceProfile
     * @param module Module name from sheet
     * @return int[] {passCount, failCount}
     */
    private static int[] runModule(WebDriver driver, DeviceProfile device, String module) {
        switch (module.toLowerCase().trim()) {
            case "userlogin": return MobileUserLogin.execute(driver, device);
            case "marquee":   return MobileMarquee.execute(driver, device);
            case "popup":     return MobilePopup.execute(driver, device);
            default:
                System.out.println("[MobileMain] Unknown module: '" + module + "' — SKIPPED");
                if (Main.test != null)
                    Main.test.log(Status.SKIP,
                        "Module '" + module + "' not mapped in MobileMain. Skipped.");
                return new int[]{0, 0};
        }
    }

    // ── Private Helpers ───────────────────────────────────────────────────────

    /**
     * Resolves array of DeviceProfile enums from the device name strings.
     * Skips unknown names with a warning.
     */
    private static DeviceProfile[] resolveDevices(String[] keys) {
        java.util.List<DeviceProfile> list = new java.util.ArrayList<>();
        for (String key : keys) {
            String trimmed = key.trim().toUpperCase();
            try {
                list.add(DeviceProfile.valueOf(trimmed));
            } catch (IllegalArgumentException e) {
                System.out.println("[MobileMain] Unknown device skipped: '" + trimmed + "'");
            }
        }
        return list.toArray(new DeviceProfile[0]);
    }

    /**
     * Derives PASS / FAIL / PARTIAL / SKIP based on counts.
     */
    private static String deriveStatus(int pass, int fail) {
        if (pass > 0 && fail == 0) return "PASS";
        if (fail > 0 && pass == 0) return "FAIL";
        if (pass > 0 && fail > 0)  return "PARTIAL";
        return "SKIP";
    }

    /**
     * Logs module + device summary to ExtentReport.
     */
    private static void logToReport(String status, String module,
                                     int[] result, DeviceProfile device) {
        String msg = "[" + device.getDisplayName() + "] "
            + module + " -> " + status
            + " | PASS: " + result[0] + " | FAIL: " + result[1];

        if (Main.test == null) return;
        switch (status) {
            case "PASS":    Main.test.log(Status.PASS,    msg); break;
            case "FAIL":    Main.test.log(Status.FAIL,    msg); break;
            case "PARTIAL": Main.test.log(Status.WARNING, msg); break;
            default:        Main.test.log(Status.SKIP,    msg); break;
        }
    }

    private static Properties loadMobileProperties() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("src/main/resources/mobile.properties")) {
            props.load(fis);
        } catch (IOException e) {
        }
        return props;
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }
}
